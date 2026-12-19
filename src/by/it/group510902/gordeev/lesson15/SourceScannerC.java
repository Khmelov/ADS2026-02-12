package by.it.group510902.gordeev.lesson15;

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
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

public class SourceScannerC {

    // копия: число правок < 10, то есть не больше 9
    private static final int MAX_EDITS = 9;
    private static final int BUCKETS = 256;
    private static final Charset CP1251 = Charset.forName("windows-1251");
    private static final ThreadLocal<int[][]> BUFFERS = ThreadLocal.withInitial(() -> new int[2][0]);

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

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() && file.getFileName().toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        // Чтение и подготовка текстов: ввод-вывод, поэтому потоков больше, чем ядер
        int threads = Math.max(8, Runtime.getRuntime().availableProcessors() * 2);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Doc> list = new ArrayList<>();
        try {
            List<Future<Doc>> futures = new ArrayList<>(files.size());
            for (Path file : files) {
                futures.add(pool.submit(() -> load(root, file)));
            }
            for (Future<Doc> f : futures) {
                Doc d = f.get();
                if (d != null) {
                    list.add(d);
                }
            }
        } finally {
            pool.shutdown();
        }

        // Сортировка по длине: сравниваем только тексты, длины которых
        // отличаются не больше чем на MAX_EDITS (иначе расстояние заведомо >= 10)
        list.sort(Comparator.comparingInt((Doc d) -> d.text.length).thenComparing(d -> d.path));
        Doc[] docs = list.toArray(new Doc[0]);
        int n = docs.length;

        int[][] found = new int[n][];
        IntStream.range(0, n).parallel().forEach(i -> found[i] = findCopies(docs, i));

        Map<String, TreeSet<String>> graph = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            for (int j : found[i]) {
                graph.computeIfAbsent(docs[i].path, k -> new TreeSet<>()).add(docs[j].path);
                graph.computeIfAbsent(docs[j].path, k -> new TreeSet<>()).add(docs[i].path);
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, TreeSet<String>> e : graph.entrySet()) {
            out.append(e.getKey()).append('\n');
            for (String copy : e.getValue()) {
                out.append(copy).append('\n');
            }
        }
        System.out.print(out);
    }

    private static Doc load(Path root, Path file) {
        String text;
        try {
            text = decode(Files.readAllBytes(file));
        } catch (IOException e) {
            return null;
        }
        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return null; // тесты не обрабатываем
        }
        char[] normalized = collapse(removeHeaderLines(stripComments(text)));
        return new Doc(root.relativize(file).toString(), normalized);
    }

    // Строгий UTF-8; если файл не в UTF-8 (MalformedInputException) - windows-1251
    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, CP1251);
        }
    }

    // Удаление комментариев за один проход O(n).
    // Содержимое строк, символов и текстовых блоков копируется как есть.
    private static String stripComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) i++;
                i = Math.min(n, i + 2);
            } else if (c == '"' && s.startsWith("\"\"\"", i)) {
                sb.append("\"\"\"");
                i += 3;
                while (i < n) {
                    char d = s.charAt(i);
                    if (d == '\\' && i + 1 < n) {
                        sb.append(d).append(s.charAt(i + 1));
                        i += 2;
                    } else if (s.startsWith("\"\"\"", i)) {
                        sb.append("\"\"\"");
                        i += 3;
                        break;
                    } else {
                        sb.append(d);
                        i++;
                    }
                }
            } else if (c == '"' || c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        sb.append(s.charAt(i));
                        i++;
                    } else if (d == c || d == '\n') {
                        break;
                    }
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // Удаление строк package и import (один проход)
    private static String removeHeaderLines(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            end = (end < 0) ? n : end + 1;
            int i = pos;
            while (i < end && (text.charAt(i) <= ' ' || text.charAt(i) == '\uFEFF')) i++;
            if (!(startsWithWord(text, i, end, "package") || startsWithWord(text, i, end, "import"))) {
                sb.append(text, pos, end);
            }
            pos = end;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String t, int i, int to, String word) {
        int e = i + word.length();
        return e < to && t.startsWith(word, i) && t.charAt(e) <= ' ';
    }

    // Каждая последовательность символов с кодом < 33 -> один пробел, плюс trim()
    private static char[] collapse(String s) {
        int n = s.length();
        char[] out = new char[n];
        int len = 0;
        boolean space = false;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space && len > 0) {
                    out[len++] = ' ';
                }
                space = false;
                out[len++] = c;
            }
        }
        return Arrays.copyOf(out, len);
    }

    private static int[] findCopies(Doc[] docs, int i) {
        Doc a = docs[i];
        int[] res = new int[8];
        int cnt = 0;
        for (int j = i + 1; j < docs.length; j++) {
            Doc b = docs[j];
            if (b.text.length - a.text.length > MAX_EDITS) {
                break; // дальше только более длинные
            }
            if (mayBeClose(a.hist, b.hist) && withinDistance(a.text, b.text, MAX_EDITS)) {
                if (cnt == res.length) {
                    res = Arrays.copyOf(res, cnt * 2);
                }
                res[cnt++] = j;
            }
        }
        return Arrays.copyOf(res, cnt);
    }

    // Нижняя оценка расстояния по гистограммам символов:
    // нужно как минимум max(добавить, удалить) символов
    private static boolean mayBeClose(int[] a, int[] b) {
        int pos = 0;
        int neg = 0;
        for (int k = 0; k < BUCKETS; k++) {
            int d = b[k] - a[k];
            if (d > 0) pos += d;
            else neg -= d;
        }
        return pos <= MAX_EDITS && neg <= MAX_EDITS;
    }

    // Расстояние Левенштейна <= k? Полоса шириной 2k+1: O(n*k) вместо O(n*m),
    // с досрочным выходом, если минимум в строке уже больше k
    static boolean withinDistance(char[] a, char[] b, int k) {
        int n = a.length;
        int m = b.length;
        if (Math.abs(n - m) > k) {
            return false;
        }
        int[][] buf = BUFFERS.get();
        if (buf[0].length < m + 1) {
            buf[0] = new int[m + 1];
            buf[1] = new int[m + 1];
        }
        int[] prev = buf[0];
        int[] cur = buf[1];
        final int inf = k + 1;

        for (int j = 0; j <= m; j++) {
            prev[j] = Math.min(j, inf);
        }
        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - k);
            int hi = Math.min(m, i + k);
            cur[lo - 1] = (lo == 1) ? Math.min(i, inf) : inf;
            int rowMin = cur[lo - 1];
            char ca = a[i - 1];
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b[j - 1] ? 0 : 1);
                int t = prev[j] + 1;
                if (t < v) v = t;
                t = cur[j - 1] + 1;
                if (t < v) v = t;
                if (v > inf) v = inf;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (hi + 1 <= m) {
                cur[hi + 1] = inf;
            }
            if (rowMin > k) {
                return false;
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[m] <= k;
    }
}

