package by.it.group551001.kuzminich.lesson15;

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
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerC {

    // Копии: число правок строго меньше 10, т.е. не больше 9.
    private static final int MAX_EDITS = 9;

    public static void main(String[] args) throws IOException {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        // 1. Ищем все *.java (только чтение).
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(root)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        // 2. Читаем, пропускаем тесты, нормализуем тексты.
        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (Path file : javaFiles) {
            String text = readSafely(file);
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue; // тесты не участвуют
            }
            texts.add(normalize(text));
            paths.add(root.relativize(file).toString());
        }

        int n = texts.size();

        // 3. Индексы файлов, отсортированные по длине текста
        //    (нужно для отсечения пар по разнице длин).
        Integer[] byLength = new Integer[n];
        for (int i = 0; i < n; i++) {
            byLength[i] = i;
        }
        Arrays.sort(byLength, Comparator.comparingInt(i -> texts.get(i).length()));

        // 4. Для каждого файла собираем список его копий.
        List<List<String>> copies = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            copies.add(new ArrayList<>());
        }

        for (int a = 0; a < n; a++) {
            int i = byLength[a];
            String ti = texts.get(i);
            for (int b = a + 1; b < n; b++) {
                int j = byLength[b];
                String tj = texts.get(j);
                // Дальше тексты только длиннее: если разница уже >= 10,
                // то для всех следующих она тоже >= 10. Выходим из цикла.
                if (tj.length() - ti.length() > MAX_EDITS) {
                    break;
                }
                if (isCopy(ti, tj)) {
                    copies.get(i).add(paths.get(j));
                    copies.get(j).add(paths.get(i)); // отношение симметрично
                }
            }
        }

        // 5. Вывод: файлы с копиями в лексикографическом порядке,
        //    под каждым - его копии, тоже по порядку.
        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        Arrays.sort(order, Comparator.comparing(paths::get));

        StringBuilder out = new StringBuilder();
        for (int idx : order) {
            List<String> list = copies.get(idx);
            if (list.isEmpty()) {
                continue;
            }
            list.sort(Comparator.naturalOrder());
            out.append(paths.get(idx)).append('\n');
            for (String copy : list) {
                out.append(copy).append('\n');
            }
        }
        System.out.print(out);
    }

    // ---------- Чтение без MalformedInputException ----------

    // Читаем сырые байты и декодируем сами: битые байты пропускаем.
    private static String readSafely(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // ---------- Нормализация текста ----------

    private static String normalize(String text) {
        String s = removeComments(text);          // O(n)
        s = removePackageAndImports(s);           // O(n)
        s = collapseWhitespace(s);                // O(n)
        return s.trim();
    }

    // Серия символов с кодом < 33 превращается в один пробел.
    private static String collapseWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean inSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inSpace) {
                    sb.append(' ');
                    inSpace = true;
                }
            } else {
                sb.append(c);
                inSpace = false;
            }
        }
        return sb.toString();
    }

    // Удаление строк package и import за один проход по строкам.
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;
        while (lineStart < n) {
            int nl = text.indexOf('\n', lineStart);
            int lineEnd = (nl == -1) ? n : nl + 1;

            int i = lineStart;
            while (i < lineEnd && text.charAt(i) < 33) {
                i++;
            }
            boolean service = i < lineEnd
                    && (startsWithWord(text, i, lineEnd, "package")
                    || startsWithWord(text, i, lineEnd, "import"));
            if (!service) {
                sb.append(text, lineStart, lineEnd);
            }
            lineStart = lineEnd;
        }
        return sb.toString();
    }

    // Слово word на позиции pos, а за ним пробельный символ
    // (чтобы не задеть, например, "important = 5;").
    private static boolean startsWithWord(String text, int pos, int end, String word) {
        int after = pos + word.length();
        return text.startsWith(word, pos) && after < end && text.charAt(after) < 33;
    }

    // ---------- Удаление комментариев (конечный автомат, O(n)) ----------

    private enum State { CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, CHAR, TEXT_BLOCK }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        State state = State.CODE;
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case CODE:
                    if (c == '/' && next == '/') {
                        state = State.LINE_COMMENT;
                        i += 2;
                    } else if (c == '/' && next == '*') {
                        state = State.BLOCK_COMMENT;
                        i += 2;
                    } else if (c == '"') {
                        if (text.startsWith("\"\"\"", i)) {
                            state = State.TEXT_BLOCK;
                            sb.append("\"\"\"");
                            i += 3;
                        } else {
                            state = State.STRING;
                            sb.append(c);
                            i++;
                        }
                    } else if (c == '\'') {
                        state = State.CHAR;
                        sb.append(c);
                        i++;
                    } else {
                        sb.append(c);
                        i++;
                    }
                    break;

                case LINE_COMMENT:
                    if (c == '\n' || c == '\r') {
                        state = State.CODE;
                        sb.append(c);
                    }
                    i++;
                    break;

                case BLOCK_COMMENT:
                    if (c == '*' && next == '/') {
                        state = State.CODE;
                        i += 2;
                    } else {
                        i++;
                    }
                    break;

                case STRING:
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i += 2;
                    } else {
                        if (c == '"' || c == '\n') {
                            state = State.CODE;
                        }
                        i++;
                    }
                    break;

                case CHAR:
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i += 2;
                    } else {
                        if (c == '\'' || c == '\n') {
                            state = State.CODE;
                        }
                        i++;
                    }
                    break;

                case TEXT_BLOCK:
                    if (c == '\\' && i + 1 < n) {
                        sb.append(c).append(next);
                        i += 2;
                    } else if (text.startsWith("\"\"\"", i)) {
                        sb.append("\"\"\"");
                        state = State.CODE;
                        i += 3;
                    } else {
                        sb.append(c);
                        i++;
                    }
                    break;
            }
        }
        return sb.toString();
    }

    // ---------- Расстояние Левенштейна с ограничением ----------

    // true, если расстояние между a и b не больше MAX_EDITS (т.е. < 10).
    private static boolean isCopy(String a, String b) {
        if (a.equals(b)) {
            return true;
        }
        return boundedLevenshtein(a, b, MAX_EDITS) <= MAX_EDITS;
    }

    // Возвращает точное расстояние, если оно <= k, иначе k + 1.
    // Считаем только "полосу" шириной 2k+1 вокруг диагонали: O(n * k).
    private static int boundedLevenshtein(String a, String b, int k) {
        // Общие начало и конец расстояние не меняют - отбрасываем.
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
        String s = a.substring(start, endA);
        String t = b.substring(start, endB);

        // Пусть s - более короткая строка.
        if (s.length() > t.length()) {
            String tmp = s;
            s = t;
            t = tmp;
        }
        int n = s.length();
        int m = t.length();
        final int INF = k + 1;

        if (m - n > k) {
            return INF;
        }
        if (n == 0) {
            return m; // m <= k по проверке выше
        }

        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) {
            prev[j] = (j <= k) ? j : INF;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - k);
            int to = Math.min(m, i + k);

            cur[from - 1] = (from == 1) ? Math.min(i, INF) : INF;
            if (to < m) {
                cur[to + 1] = INF; // граница полосы для следующей строки
            }

            int rowMin = INF;
            char sc = s.charAt(i - 1);
            for (int j = from; j <= to; j++) {
                int cost = (sc == t.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(prev[j - 1] + cost,
                        Math.min(prev[j] + 1, cur[j - 1] + 1));
                if (v > INF) {
                    v = INF;
                }
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (rowMin > k) {
                return INF; // ранний выход: дальше лучше не станет
            }
            int[] swap = prev;
            prev = cur;
            cur = swap;
        }
        return Math.min(prev[m], INF);
    }
}