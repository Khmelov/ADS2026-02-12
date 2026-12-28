package by.it.group551002.mazin.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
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
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {
    private static final int MAX_EDITS = 9; // копия: число правок < 10
    private static final Charset WIN_1251 = Charset.forName("windows-1251");

    private static class Doc {
        final String path;
        final char[] text;
        final int[] freq; // частотный профиль ASCII для быстрого отсечения

        Doc(String path, char[] text) {
            this.path = path;
            this.text = text;
            this.freq = buildFreq(text);
        }

        private static int[] buildFreq(char[] text) {
            int[] f = new int[128];
            for (char c : text) {
                if (c < 128) {
                    f[c]++;
                }
            }
            return f;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();
        }

        // Параллельное чтение и нормализация файлов
        List<Doc> docs = files.parallelStream()
                .map(p -> processFile(root, p))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(d -> d.text.length))
                .toList();

        int k = docs.size();
        List<TreeSet<String>> copies = new ArrayList<>(k);
        for (int i = 0; i < k; i++) {
            copies.add(new TreeSet<>());
        }

        // Переиспользуемые буферы DP для каждого потока
        ThreadLocal<int[][]> dpBuffers = ThreadLocal.withInitial(() -> new int[2][65536]);

        // Параллельный поиск дубликатов
        IntStream.range(0, k).parallel().forEach(i -> {
            Doc docA = docs.get(i);
            char[] a = docA.text;
            int[][] bufs = dpBuffers.get();

            for (int j = i + 1; j < k; j++) {
                Doc docB = docs.get(j);
                char[] b = docB.text;

                if (b.length - a.length > MAX_EDITS) {
                    break; // дальше длины только растут
                }

                // 1. Быстрая проверка по частотам символов
                if (!checkFreq(docA.freq, docB.freq, MAX_EDITS)) {
                    continue;
                }

                // 2. Усеченный Левенштейн с отбрасыванием общих префиксов/суффиксов
                if (isDistanceWithin(a, b, MAX_EDITS, bufs)) {
                    synchronized (copies.get(i)) {
                        copies.get(i).add(docB.path);
                    }
                    synchronized (copies.get(j)) {
                        copies.get(j).add(docA.path);
                    }
                }
            }
        });

        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            if (!copies.get(i).isEmpty()) {
                order.add(i);
            }
        }
        order.sort(Comparator.comparing(i -> docs.get(i).path));

        StringBuilder out = new StringBuilder();
        for (int i : order) {
            out.append(docs.get(i).path).append('\n');
            for (String copy : copies.get(i)) {
                out.append(copy).append('\n');
            }
        }
        System.out.print(out);
    }

    private static Doc processFile(Path root, Path p) {
        try {
            String text = readText(p);
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }
            text = removeComments(text);
            text = removePackageAndImports(text);
            char[] cleaned = collapseWhitespaceToChars(text);
            return new Doc(root.relativize(p).toString(), cleaned);
        } catch (IOException e) {
            return null;
        }
    }

    private static String readText(Path p) throws IOException {
        byte[] bytes = Files.readAllBytes(p);
        try {
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return new String(bytes, WIN_1251);
        }
    }

    // Примечание: Files.readString лучше отлавливает MalformedInputException,
    // поэтому для строгого соответствия кодировкам оставим fallback через Files.readString:
    /*
    private static String readText(Path p) throws IOException {
        try {
            return Files.readString(p);
        } catch (MalformedInputException e) {
            return new String(Files.readAllBytes(p), WIN_1251);
        }
    }
    */

    private static boolean checkFreq(int[] f1, int[] f2, int max) {
        int diff = 0;
        int limit = max * 2;
        for (int i = 0; i < 128; i++) {
            diff += Math.abs(f1[i] - f2[i]);
            if (diff > limit) {
                return false;
            }
        }
        return true;
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);
                if (next == '/') {
                    i += 2;
                    while (i < n && text.charAt(i) != '\n') {
                        i++;
                    }
                    continue;
                } else if (next == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                        i++;
                    }
                    i += 2;
                    sb.append(' ');
                    continue;
                }
            }
            if (c == '"' || c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    sb.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (ch == c) {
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

    private static String removePackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1;
            int i = pos;
            while (i < next && text.charAt(i) <= ' ') {
                i++;
            }
            if (!startsWithWord(text, i, next, "package") && !startsWithWord(text, i, next, "import")) {
                sb.append(text, pos, next);
            }
            pos = next;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String text, int i, int limit, String word) {
        int len = word.length();
        return i + len < limit && text.startsWith(word, i) && text.charAt(i + len) <= ' ';
    }

    // Объединяет collapseWhitespace() + trim() + toCharArray() за один проход
    private static char[] collapseWhitespaceToChars(String text) {
        int len = text.length();
        char[] buf = new char[len];
        int outIdx = 0;
        boolean space = false;

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (outIdx > 0) { // автоматически игнорируем ведущие пробелы (trim)
                    space = true;
                }
            } else {
                if (space) {
                    buf[outIdx++] = ' ';
                    space = false;
                }
                buf[outIdx++] = c;
            }
        }
        return Arrays.copyOf(buf, outIdx);
    }

    private static boolean isDistanceWithin(char[] a, char[] b, int max, int[][] bufs) {
        int start = 0;
        int endA = a.length;
        int endB = b.length;

        // Обрезаем общий префикс
        while (start < endA && start < endB && a[start] == b[start]) {
            start++;
        }
        // Обрезаем общий суффикс
        while (endA > start && endB > start && a[endA - 1] == b[endB - 1]) {
            endA--;
            endB--;
        }

        int n = endA - start;
        int m = endB - start;

        if (Math.abs(n - m) > max) {
            return false;
        }
        if (n == 0) {
            return m <= max;
        }
        if (m == 0) {
            return n <= max;
        }

        // Гарантируем выделение буфера достаточного размера
        if (bufs[0].length <= m) {
            int newSize = Math.max(m + 1, bufs[0].length * 2);
            bufs[0] = new int[newSize];
            bufs[1] = new int[newSize];
        }

        int[] prev = bufs[0];
        int[] cur = bufs[1];
        int inf = max + 1;

        for (int j = 0; j <= m; j++) {
            prev[j] = (j <= max) ? j : inf;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - max);
            int to = Math.min(m, i + max);

            cur[from - 1] = (from == 1) ? i : inf;
            int rowMin = cur[from - 1];
            char ca = a[start + i - 1];
            for (int j = from; j <= to; j++) {
                int cost = (ca == b[start + j - 1]) ? 0 : 1;
                int v = Math.min(prev[j - 1] + cost, Math.min(prev[j] + 1, cur[j - 1] + 1));
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (to < m) {
                cur[to + 1] = inf;
            }
            if (rowMin > max) {
                return false;
            }
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m] <= max;
    }
}