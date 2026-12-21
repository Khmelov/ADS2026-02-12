package by.it.group551004.frantskevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

// Поиск копий: тексты (без package/import и комментариев, пробельные последовательности -> один пробел)
// считаются копиями, если расстояние Левенштейна < 10.
//
// Оптимизации: 1) пары с разницей длин >= 10 отбрасываются сразу (тексты отсортированы по длине);
// 2) общие префикс и суффикс срезаются; 3) фильтр по частотам символов; 4) параллельные потоки;
// 5) динамика считается только в полосе шириной 2K+1
// (K = 9), т.е. O(n*K) вместо O(n*m), с досрочным выходом, когда минимум строки превысил K.
public class SourceScannerC {

    private static final int K = 9;           // максимум правок, при котором текст ещё считается копией
    private static final int INF = 1 << 20;
    private static final int HIST = 64;

    private static class Doc {
        final String path;
        final String text;
        final int[] hist = new int[HIST];  // частоты символов (по модулю HIST) - дешёвый фильтр

        Doc(String path, String text) {
            this.path = path;
            this.text = text;
            for (int i = 0; i < text.length(); i++) {
                hist[text.charAt(i) % HIST]++;
            }
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
        }

        // чтение и подготовка текстов независимы между файлами - делаем параллельно
        List<Doc> docs = files.parallelStream()
                .map(file -> {
                    String text = readIgnoringErrors(file);
                    if (text == null || isTest(text)) {
                        return null;
                    }
                    text = collapseSpaces(removeComments(removePackageAndImports(text)));
                    return new Doc(root.relativize(file).toString(), text);
                })
                .filter(d -> d != null)
                .sorted((x, y) -> Integer.compare(x.text.length(), y.text.length()))
                .collect(Collectors.toList());

        int count = docs.size();
        int[][] matches = new int[count][];   // для каждого i - индексы j > i, являющиеся его копиями
        IntStream.range(0, count).parallel().forEach(i -> {
            Doc a = docs.get(i);
            int[] found = new int[4];
            int size = 0;
            for (int j = i + 1; j < count; j++) {
                Doc b = docs.get(j);
                if (b.text.length() - a.text.length() > K) {
                    break;                    // дальше тексты только длиннее
                }
                if (similarLetters(a.hist, b.hist) && isCopy(a.text, b.text)) {
                    if (size == found.length) {
                        found = Arrays.copyOf(found, size * 2);
                    }
                    found[size++] = j;
                }
            }
            matches[i] = Arrays.copyOf(found, size);
        });

        TreeMap<String, TreeSet<String>> copies = new TreeMap<>();
        for (int i = 0; i < count; i++) {
            for (int j : matches[i]) {
                String pa = docs.get(i).path;
                String pb = docs.get(j).path;
                copies.computeIfAbsent(pa, x -> new TreeSet<>()).add(pb);
                copies.computeIfAbsent(pb, x -> new TreeSet<>()).add(pa);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (var entry : copies.entrySet()) {
            sb.append(entry.getKey()).append('\n');
            for (String copy : entry.getValue()) {
                sb.append(copy).append('\n');
            }
        }
        System.out.print(sb);
    }

    // Одна правка меняет сумму |разностей частот| не более чем на 2, значит при K правках она <= 2K.
    static boolean similarLetters(int[] x, int[] y) {
        int diff = 0;
        for (int i = 0; i < HIST; i++) {
            diff += Math.abs(x[i] - y[i]);
            if (diff > 2 * K) {
                return false;
            }
        }
        return true;
    }

    // true, если расстояние Левенштейна между a и b не больше K (т.е. меньше 10)
    static boolean isCopy(String a, String b) {
        int start = 0;
        int endA = a.length();
        int endB = b.length();
        while (start < endA && start < endB && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        int n = endA - start;
        int m = endB - start;
        if (Math.abs(n - m) > K) {
            return false;
        }
        if (n == 0 || m == 0) {
            return Math.max(n, m) <= K;
        }

        int[] prev = new int[m + 2];
        int[] cur = new int[m + 2];
        Arrays.fill(prev, INF);
        Arrays.fill(cur, INF);
        for (int j = 0; j <= Math.min(m, K); j++) {
            prev[j] = j;
        }
        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - K);
            int hi = Math.min(m, i + K);
            cur[lo - 1] = lo == 1 ? i : INF;
            int rowMin = cur[lo - 1];
            char ca = a.charAt(start + i - 1);
            for (int j = lo; j <= hi; j++) {
                int cost = ca == b.charAt(start + j - 1) ? 0 : 1;
                int v = Math.min(prev[j - 1] + cost, Math.min(prev[j] + 1, cur[j - 1] + 1));
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            cur[hi + 1] = INF;
            if (rowMin > K) {
                return false;
            }
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m] <= K;
    }

    static String readIgnoringErrors(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    static boolean isTest(String text) {
        return text.contains("@" + "Test") || text.contains("org.junit." + "Test");
    }

    static String removePackageAndImports(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;
        while (lineStart < n) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = lineEnd < 0 ? n : lineEnd + 1;
            int i = lineStart;
            while (i < next && text.charAt(i) < 33 && text.charAt(i) != '\n') {
                i++;
            }
            if (!startsWithWord(text, i, next, "package") && !startsWithWord(text, i, next, "import")) {
                out.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return out.toString();
    }

    private static boolean startsWithWord(String text, int from, int to, String word) {
        int end = from + word.length();
        return end < to && text.startsWith(word, from) && text.charAt(end) < 33;
    }

    private enum State { CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, CHAR, TEXT_BLOCK }

    static String removeComments(String text) {
        StringBuilder out = new StringBuilder(text.length());
        State state = State.CODE;
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            char d = i + 1 < n ? text.charAt(i + 1) : '\0';
            switch (state) {
                case CODE:
                    if (c == '/' && d == '/') {
                        state = State.LINE_COMMENT;
                        i += 2;
                    } else if (c == '/' && d == '*') {
                        state = State.BLOCK_COMMENT;
                        i += 2;
                    } else if (c == '"' && text.startsWith("\"\"\"", i)) {
                        state = State.TEXT_BLOCK;
                        out.append("\"\"\"");
                        i += 3;
                    } else if (c == '"') {
                        state = State.STRING;
                        out.append(c);
                        i++;
                    } else if (c == '\'') {
                        state = State.CHAR;
                        out.append(c);
                        i++;
                    } else {
                        out.append(c);
                        i++;
                    }
                    break;
                case LINE_COMMENT:
                    if (c == '\n') {
                        state = State.CODE;
                        out.append(c);
                    }
                    i++;
                    break;
                case BLOCK_COMMENT:
                    if (c == '*' && d == '/') {
                        state = State.CODE;
                        out.append(' ');  // комментарий разделяет токены: a/**/b не склеивается
                        i += 2;
                    } else {
                        i++;
                    }
                    break;
                case STRING:
                case CHAR:
                    out.append(c);
                    if (c == '\\' && i + 1 < n) {
                        out.append(d);
                        i += 2;
                    } else {
                        if ((state == State.STRING && c == '"') || (state == State.CHAR && c == '\'')
                                || c == '\n') {
                            state = State.CODE;
                        }
                        i++;
                    }
                    break;
                case TEXT_BLOCK:
                    if (c == '\\' && i + 1 < n) {
                        out.append(c).append(d);
                        i += 2;
                    } else if (text.startsWith("\"\"\"", i)) {
                        out.append("\"\"\"");
                        state = State.CODE;
                        i += 3;
                    } else {
                        out.append(c);
                        i++;
                    }
                    break;
            }
        }
        return out.toString();
    }

    // Каждая последовательность символов с кодом < 33 -> один пробел, затем trim
    static String collapseSpaces(String text) {
        StringBuilder out = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space && out.length() > 0) {
                    out.append(' ');
                }
                space = false;
                out.append(c);
            }
        }
        return out.toString();
    }
}
