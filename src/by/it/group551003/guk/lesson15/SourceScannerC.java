package by.it.group551003.guk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    // Маркеры собраны из частей, чтобы этот файл сам не считался тестом
    private static final String MARK_1 = "@" + "Test";
    private static final String MARK_2 = "org.junit." + "Test";

    /** Копии: число правок строго меньше 10, т.е. расстояние <= 9. */
    private static final int K = 9;
    private static final int BUCKETS = 128;

    private static class Doc {
        final String path;
        final char[] text;
        final int[] hist;

        Doc(String path, char[] text) {
            this.path = path;
            this.text = text;
            this.hist = new int[BUCKETS];
            for (char c : text) {
                hist[c & (BUCKETS - 1)]++;
            }
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);
        if (!Files.isDirectory(root)) {
            System.err.println("Каталог не найден: " + root);
            return;
        }

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        // Чтение и подготовка текстов выполняются параллельно (только чтение с диска)
        List<Doc> list = files.parallelStream()
                .map(f -> process(root, f))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        list.sort(Comparator.comparing((Doc d) -> d.path));

        final Doc[] docs = list.toArray(new Doc[0]);
        final int n = docs.length;

        // Индексы, упорядоченные по длине: сравнивать нужно только тексты,
        // длины которых отличаются не более чем на K
        Integer[] boxed = new Integer[n];
        for (int i = 0; i < n; i++) boxed[i] = i;
        Arrays.sort(boxed, Comparator.comparingInt((Integer i) -> docs[i].text.length));
        final int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = boxed[i];

        // Для каждой пары (a, b) проверка выполняется один раз, параллельно по a
        final int[][] found = new int[n][];
        IntStream.range(0, n).parallel().forEach(p -> found[order[p]] = findCopies(docs, order, p));

        // Симметричное отношение "копия"; индексы совпадают с порядком путей
        List<TreeSet<Integer>> adj = new ArrayList<TreeSet<Integer>>(n);
        for (int i = 0; i < n; i++) adj.add(new TreeSet<Integer>());
        for (int a = 0; a < n; a++) {
            for (int b : found[a]) {
                adj.get(a).add(b);
                adj.get(b).add(a);
            }
        }

        StringBuilder out = new StringBuilder();
        for (int a = 0; a < n; a++) {
            TreeSet<Integer> copies = adj.get(a);
            if (copies.isEmpty()) continue;
            out.append(docs[a].path).append('\n');
            for (int b : copies) {
                out.append(docs[b].path).append('\n');
            }
            out.append('\n');
        }
        System.out.print(out);
    }

    private static int[] findCopies(Doc[] d, int[] order, int p) {
        Doc da = d[order[p]];
        int[] buf = new int[4];
        int cnt = 0;
        for (int q = p + 1; q < order.length; q++) {
            Doc db = d[order[q]];
            if (db.text.length - da.text.length > K) break; // дальше только длиннее
            if (isCopy(da, db)) {
                if (cnt == buf.length) buf = Arrays.copyOf(buf, cnt * 2);
                buf[cnt++] = order[q];
            }
        }
        return Arrays.copyOf(buf, cnt);
    }

    private static boolean isCopy(Doc a, Doc b) {
        // Нижняя оценка по гистограммам символов: одна правка меняет её не более чем на 1
        int pos = 0, neg = 0;
        for (int i = 0; i < BUCKETS; i++) {
            int diff = a.hist[i] - b.hist[i];
            if (diff > 0) pos += diff; else neg -= diff;
        }
        if (Math.max(pos, neg) > K) return false;
        return withinDistance(a.text, b.text, K);
    }

    /**
     * Ограниченное расстояние Левенштейна (полоса Укконена), O(n*K) вместо O(n*m).
     * Общие префикс и суффикс отбрасываются, при превышении порога выход досрочно.
     */
    private static boolean withinDistance(char[] a, char[] b, int k) {
        if (a.length > b.length) {
            char[] t = a; a = b; b = t;
        }
        int n = a.length, m = b.length;
        if (m - n > k) return false;

        int s = 0;
        while (s < n && a[s] == b[s]) s++;
        int e = 0;
        while (e < n - s && a[n - 1 - e] == b[m - 1 - e]) e++;
        int la = n - s - e, lb = m - s - e;
        if (la == 0) return lb <= k;

        final int inf = k + 1;
        int[] prev = new int[lb + 2];
        int[] cur = new int[lb + 2];
        for (int j = 0; j <= lb; j++) prev[j] = j <= k ? j : inf;

        for (int i = 1; i <= la; i++) {
            int lo = Math.max(1, i - k);
            int hi = Math.min(lb, i + k);
            char ca = a[s + i - 1];
            int rowMin = inf;
            if (lo == 1) {
                cur[0] = Math.min(i, inf);
                rowMin = cur[0];
            } else {
                cur[lo - 1] = inf;
            }
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b[s + j - 1] ? 0 : 1);
                int t = prev[j] + 1;
                if (t < v) v = t;
                t = cur[j - 1] + 1;
                if (t < v) v = t;
                if (v > inf) v = inf;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (hi < lb) cur[hi + 1] = inf;
            if (rowMin > k) return false;
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[lb] <= k;
    }

    // ------------------------------------------------------------------
    // Подготовка текста
    // ------------------------------------------------------------------

    private static Doc process(Path root, Path file) {
        String text;
        try {
            text = read(file);
        } catch (IOException e) {
            return null; // нечитаемый файл пропускаем
        }
        if (text.contains(MARK_1) || text.contains(MARK_2)) {
            return null; // тесты не обрабатываем
        }
        text = stripComments(text);
        char[] clean = collapse(text, headerEnd(text));
        return new Doc(root.relativize(file).toString(), clean);
    }

    /**
     * Корректная обработка MalformedInputException: строгое декодирование
     * (REPORT) сначала в UTF-8, затем в windows-1251, и в крайнем случае
     * в ISO-8859-1, который принимает любые байты без ошибок.
     */
    private static String read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        List<Charset> candidates = new ArrayList<Charset>();
        candidates.add(StandardCharsets.UTF_8);
        if (Charset.isSupported("windows-1251")) {
            candidates.add(Charset.forName("windows-1251"));
        }
        for (Charset cs : candidates) {
            try {
                return cs.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
            } catch (CharacterCodingException e) {
                // пробуем следующую кодировку
            }
        }
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    /**
     * Удаление комментариев одним проходом, O(n). Комментарий заменяется
     * пробелом/переводом строки. Содержимое строковых и символьных литералов
     * и текстовых блоков не затрагивается.
     */
    private static String stripComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            char d = (i + 1 < n) ? s.charAt(i + 1) : 0;

            if (c == '/' && d == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && d == '*') {
                i += 2;
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) i++;
                i = Math.min(n, i + 2);
                sb.append(' ');
            } else if (c == '"') {
                if (i + 2 < n && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                    sb.append("\"\"\"");
                    i += 3;
                    while (i < n) {
                        char x = s.charAt(i);
                        if (x == '\\' && i + 1 < n) {
                            sb.append(x).append(s.charAt(i + 1));
                            i += 2;
                        } else if (x == '"' && i + 2 < n
                                && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                            sb.append("\"\"\"");
                            i += 3;
                            break;
                        } else {
                            sb.append(x);
                            i++;
                        }
                    }
                } else {
                    i = copyLiteral(s, i, '"', sb);
                }
            } else if (c == '\'') {
                i = copyLiteral(s, i, '\'', sb);
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static int copyLiteral(String s, int i, char quote, StringBuilder sb) {
        int n = s.length();
        sb.append(quote);
        i++;
        while (i < n) {
            char x = s.charAt(i);
            if (x == '\\' && i + 1 < n) {
                sb.append(x).append(s.charAt(i + 1));
                i += 2;
            } else if (x == quote) {
                sb.append(x);
                return i + 1;
            } else if (x == '\n') {
                return i; // незакрытый литерал, за строку не выходим
            } else {
                sb.append(x);
                i++;
            }
        }
        return i;
    }

    /**
     * Позиция, с которой начинается текст после package и импортов.
     * Они всегда стоят в начале файла (комментарии уже удалены), поэтому
     * достаточно пропустить подряд идущие операторы package/import до ';'.
     */
    private static int headerEnd(String s) {
        int n = s.length();
        int i = 0;
        while (true) {
            while (i < n && s.charAt(i) < 33) i++;
            if (startsWithWord(s, i, "package") || startsWithWord(s, i, "import")) {
                int semi = s.indexOf(';', i);
                if (semi < 0) return n;
                i = semi + 1;
            } else {
                return i;
            }
        }
    }

    private static boolean startsWithWord(String s, int i, String kw) {
        int end = i + kw.length();
        return end < s.length() && s.startsWith(kw, i) && s.charAt(end) < 33;
    }

    /**
     * Каждая последовательность символов с кодом < 33 заменяется одним пробелом,
     * и сразу выполняется trim(): ведущие и завершающие пробелы не добавляются.
     */
    private static char[] collapse(String s, int from) {
        int n = s.length();
        char[] buf = new char[Math.max(0, n - from)];
        int len = 0;
        boolean pendingSpace = false;
        for (int i = from; i < n; i++) {
            char c = s.charAt(i);
            if (c < 33) {
                pendingSpace = len > 0;
            } else {
                if (pendingSpace) {
                    buf[len++] = ' ';
                    pendingSpace = false;
                }
                buf[len++] = c;
            }
        }
        return Arrays.copyOf(buf, len);
    }
}