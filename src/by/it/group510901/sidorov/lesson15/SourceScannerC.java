package by.it.group510901.sidorov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

public class SourceScannerC {

    // Копией считается текст с числом правок < 10, т.е. не больше 9
    private static final int MAX_EDITS = 9;
    private static final Charset CP1251 = Charset.forName("windows-1251");

    private record Doc(String path, char[] text, int[] hist) {
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        // 1. Сбор путей
        List<Path> files = new ArrayList<>();
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
                        files.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // 2. Чтение и очистка текстов (параллельно)
        Doc[] docs = files.parallelStream()
                .map(p -> process(root, p))
                .filter(Objects::nonNull)
                .toArray(Doc[]::new);

        // 3. Сортировка по длине: сравнивать нужно только тексты, длины которых отличаются не больше чем на MAX_EDITS
        Arrays.sort(docs, Comparator.comparingInt((Doc d) -> d.text().length)
                .thenComparing(Doc::path));
        int n = docs.length;

        // 4. Поиск копий (параллельно по i)
        @SuppressWarnings("unchecked")
        List<Integer>[] found = new List[n];
        IntStream.range(0, n).parallel().forEach(i -> {
            List<Integer> local = new ArrayList<>();
            Doc a = docs[i];
            for (int j = i + 1; j < n; j++) {
                Doc b = docs[j];
                if (b.text().length - a.text().length > MAX_EDITS) {
                    break;
                }
                if (isCopy(a, b)) {
                    local.add(j);
                }
            }
            found[i] = local;
        });

        // 5. Симметричные списки копий
        List<List<String>> copies = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            copies.add(new ArrayList<>());
        }
        for (int i = 0; i < n; i++) {
            for (int j : found[i]) {
                copies.get(i).add(docs[j].path());
                copies.get(j).add(docs[i].path());
            }
        }

        // 6. Вывод: файлы с копиями по алфавиту, под каждым его копии по алфавиту
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!copies.get(i).isEmpty()) {
                order.add(i);
            }
        }
        order.sort(Comparator.comparing(i -> docs[i].path()));

        StringBuilder out = new StringBuilder();
        for (int i : order) {
            out.append(docs[i].path()).append('\n');
            List<String> list = copies.get(i);
            list.sort(Comparator.naturalOrder());
            for (String c : list) {
                out.append(c).append('\n');
            }
            out.append('\n');
        }
        System.out.print(out);
    }

    // Чтение и очистка

    private static Doc process(Path root, Path p) {
        try {
            String text = decode(Files.readAllBytes(p));
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }
            char[] cleaned = clean(stripComments(text)).toCharArray();
            return new Doc(root.relativize(p).toString(), cleaned, histogram(cleaned));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    // Строгий UTF-8, при ошибке (MalformedInputException) файл читается как windows-1251
    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, CP1251);
        }
    }

    // Удаление комментариев за один проход O(n); литералы и текстовые блоки копируются как есть
    private static String stripComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);

            if (c == '/' && i + 1 < n) {
                char d = s.charAt(i + 1);
                if (d == '/') {
                    i += 2;
                    while (i < n && s.charAt(i) != '\n') {
                        i++;
                    }
                    continue;
                }
                if (d == '*') {
                    i += 2;
                    while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) {
                        i++;
                    }
                    i += 2;
                    continue;
                }
            }

            if (c == '"') {
                if (s.startsWith("\"\"\"", i)) {
                    sb.append("\"\"\"");
                    i += 3;
                    while (i < n) {
                        if (s.startsWith("\"\"\"", i)) {
                            sb.append("\"\"\"");
                            i += 3;
                            break;
                        }
                        char ch = s.charAt(i);
                        if (ch == '\\' && i + 1 < n) {
                            sb.append(ch).append(s.charAt(i + 1));
                            i += 2;
                        } else {
                            sb.append(ch);
                            i++;
                        }
                    }
                } else {
                    i = copyLiteral(s, i, '"', sb);
                }
                continue;
            }

            if (c == '\'') {
                i = copyLiteral(s, i, '\'', sb);
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private static int copyLiteral(String s, int i, char quote, StringBuilder sb) {
        int n = s.length();
        sb.append(quote);
        i++;
        while (i < n) {
            char ch = s.charAt(i);
            sb.append(ch);
            i++;
            if (ch == '\\' && i < n) {
                sb.append(s.charAt(i));
                i++;
            } else if (ch == quote || ch == '\n') {
                break;
            }
        }
        return i;
    }

     // Один проход: убирает строки package/import, заменяет каждую последовательность
     // символов с кодом < 33 одним пробелом; пробелы по краям не добавляются (аналог trim()).
    private static String clean(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        boolean pending = false;

        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1;

            int i = pos;
            while (i < next && text.charAt(i) <= ' ') {
                i++;
            }
            boolean skip = startsWithWord(text, i, next, "package")
                    || startsWithWord(text, i, next, "import");

            if (skip) {
                pending = true; // строка заменяется на разделитель
            } else {
                for (int k = pos; k < next; k++) {
                    char c = text.charAt(k);
                    if (c < 33) {
                        pending = true;
                    } else {
                        if (pending && sb.length() > 0) {
                            sb.append(' ');
                        }
                        pending = false;
                        sb.append(c);
                    }
                }
            }
            pos = next;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String s, int from, int limit, String word) {
        int len = word.length();
        if (from + len >= limit || !s.startsWith(word, from)) {
            return false;
        }
        char c = s.charAt(from + len);
        return c <= ' ' || c == ';';
    }

    // Сравнение

    private static int[] histogram(char[] t) {
        int[] h = new int[256];
        for (char c : t) {
            h[c & 0xFF]++;
        }
        return h;
    }

    private static boolean isCopy(Doc a, Doc b) {
        // Каждая правка меняет сумму |h1[c]-h2[c]| не больше чем на 2,
        // поэтому расстояние >= L1/2. Дешёвый фильтр перед дорогим DP.
        int l1 = 0;
        int[] ha = a.hist();
        int[] hb = b.hist();
        for (int k = 0; k < 256; k++) {
            int d = ha[k] - hb[k];
            l1 += d < 0 ? -d : d;
        }
        if (l1 > 2 * MAX_EDITS) {
            return false;
        }
        return withinDistance(a.text(), b.text(), MAX_EDITS);
    }

    // Расстояние Левенштейна не больше k? Заполняется только полоса шириной 2k+1
    // вокруг диагонали, с досрочным выходом: сложность O(n*k) вместо O(n*m)
    private static boolean withinDistance(char[] x, char[] y, int k) {
        char[] a = x;
        char[] b = y;
        if (a.length > b.length) {
            char[] t = a;
            a = b;
            b = t;
        }
        int n = a.length;
        int m = b.length;
        if (m - n > k) {
            return false;
        }
        final int inf = k + 1;

        int[] prev = new int[m + 2];
        int[] cur = new int[m + 2];
        int lim = Math.min(m, k);
        for (int j = 0; j <= lim; j++) {
            prev[j] = j;
        }
        if (lim < m) {
            prev[lim + 1] = inf;
        }

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - k);
            int hi = Math.min(m, i + k);
            cur[lo - 1] = (lo == 1) ? i : inf;
            if (hi < m) {
                cur[hi + 1] = inf;
            }
            char ac = a[i - 1];
            int rowMin = inf;
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ac == b[j - 1] ? 0 : 1);
                int del = prev[j] + 1;
                if (del < v) {
                    v = del;
                }
                int ins = cur[j - 1] + 1;
                if (ins < v) {
                    v = ins;
                }
                if (v > inf) {
                    v = inf;
                }
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (rowMin > k) {
                return false;
            }
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m] <= k;
    }
}