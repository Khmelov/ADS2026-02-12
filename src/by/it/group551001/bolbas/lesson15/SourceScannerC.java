package by.it.group551001.bolbas.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Поиск копий среди *.java файлов каталога src (только чтение).
 *
 * Оптимизации:
 *  1. очистка текста за один проход O(n) (конечный автомат);
 *  2. копией считается текст с расстоянием Левенштейна < 10, поэтому
 *     используется ограниченный алгоритм Укконена: O(n * k), k = 9,
 *     с отсечением общего префикса/суффикса и ранним выходом;
 *  3. перед вычислением расстояния пары отбрасываются по разнице длин
 *     (тексты отсортированы по длине, сравниваются только соседи в окне)
 *     и по гистограмме символов (одна правка меняет L1-расстояние
 *     гистограмм не более чем на 2);
 *  4. сравнение выполняется параллельно.
 */
public class SourceScannerC {

    /** Максимальное число правок, при котором тексты ещё считаются копиями. */
    private static final int MAX_EDITS = 9; // «число правок < 10»

    private static final class Doc {
        final String path;
        final char[] text;
        final int[] hist = new int[256];

        Doc(String path, String text) {
            this.path = path;
            this.text = text.toCharArray();
            for (char c : this.text) hist[c & 255]++;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = new File(src).toPath();
        if (!Files.isDirectory(root)) {
            System.err.println("Каталог не найден: " + src);
            return;
        }

        // ---------- 1. Сбор и очистка текстов ----------
        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.getFileName().toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .forEach(files::add);
        }

        List<Doc> list = Collections.synchronizedList(new ArrayList<>());
        files.parallelStream().forEach(p -> {
            try {
                String raw = decode(Files.readAllBytes(p));
                if (raw.contains("@Test") || raw.contains("org.junit.Test")) {
                    return; // тесты не участвуют
                }
                list.add(new Doc(p.toString(), clean(raw)));
            } catch (IOException e) {
                System.err.println("Не удалось прочитать " + p + ": " + e);
            }
        });

        Doc[] docs = list.toArray(new Doc[0]);
        Arrays.sort(docs, Comparator.comparing((Doc d) -> d.path));
        int n = docs.length;

        // ---------- 2. Поиск копий ----------
        Integer[] boxed = new Integer[n];
        for (int i = 0; i < n; i++) boxed[i] = i;
        Arrays.sort(boxed, Comparator.comparingInt((Integer i) -> docs[i].text.length));
        int[] order = new int[n]; // индексы docs по возрастанию длины текста
        for (int i = 0; i < n; i++) order[i] = boxed[i];

        int[][] copies = new int[n][];

        IntStream.range(0, n).parallel().forEach(k -> {
            int self = order[k];
            Doc a = docs[self];
            int la = a.text.length;
            int[] found = new int[8];
            int cnt = 0;

            for (int dir = -1; dir <= 1; dir += 2) {
                for (int j = k + dir; j >= 0 && j < n; j += dir) {
                    Doc b = docs[order[j]];
                    if (Math.abs(b.text.length - la) > MAX_EDITS) break;
                    if (!histogramClose(a.hist, b.hist)) continue;
                    if (levenshtein(a.text, b.text, MAX_EDITS) <= MAX_EDITS) {
                        if (cnt == found.length) found = Arrays.copyOf(found, cnt * 2);
                        found[cnt++] = order[j];
                    }
                }
            }
            if (cnt > 0) {
                int[] res = Arrays.copyOf(found, cnt);
                Arrays.sort(res); // docs уже отсортирован по пути
                copies[self] = res;
            }
        });

        // ---------- 3. Вывод ----------
        try (PrintWriter out = new PrintWriter(System.out)) {
            boolean first = true;
            for (int i = 0; i < n; i++) {
                if (copies[i] == null) continue;
                if (!first) out.println();
                first = false;
                out.println(docs[i].path);
                for (int j : copies[i]) out.println(docs[j].path);
            }
        }
    }

    // ------------------------------------------------------------------
    // Чтение: корректная обработка MalformedInputException
    // ------------------------------------------------------------------

    /**
     * Пробует кодировки по очереди в строгом режиме (REPORT).
     * Если файл не является корректным UTF-8, пробуются windows-1251 и IBM866,
     * а в крайнем случае ISO-8859-1, которая декодирует любые байты.
     * Исключение MalformedInputException (CharacterCodingException) не выходит наружу.
     */
    private static String decode(byte[] bytes) {
        String[] names = {"UTF-8", "windows-1251", "IBM866"};
        for (String name : names) {
            try {
                Charset cs = Charset.forName(name);
                String s = cs.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
                return s;
            } catch (CharacterCodingException | UnsupportedCharsetException e) {
                // пробуем следующую кодировку
            }
        }
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    // ------------------------------------------------------------------
    // Очистка текста за O(n)
    // ------------------------------------------------------------------

    /** Добавляет символ; любая последовательность символов с кодом < 33 -> один пробел. */
    private static void put(StringBuilder sb, char c) {
        if (c < 33) {
            int len = sb.length();
            if (len > 0 && sb.charAt(len - 1) != ' ') sb.append(' ');
        } else {
            sb.append(c);
        }
    }

    /**
     * Один проход: удаляет комментарии (с учётом строковых/символьных литералов
     * и text blocks), сжимает пробельные символы, затем отбрасывает package и import.
     */
    static String clean(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        if (n > 0 && s.charAt(0) == '\uFEFF') i = 1; // BOM

        while (i < n) {
            char c = s.charAt(i);

            if (c == '/' && i + 1 < n) {
                char d = s.charAt(i + 1);
                if (d == '/') {                       // однострочный комментарий
                    i += 2;
                    while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
                    put(sb, ' ');
                    continue;
                }
                if (d == '*') {                       // блочный комментарий
                    i += 2;
                    while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) i++;
                    i = Math.min(n, i + 2);
                    put(sb, ' ');
                    continue;
                }
            }

            if (c == '"') {
                if (s.startsWith("\"\"\"", i)) {      // text block
                    sb.append("\"\"\"");
                    i += 3;
                    while (i < n) {
                        char ch = s.charAt(i);
                        if (ch == '\\' && i + 1 < n) {
                            put(sb, ch);
                            put(sb, s.charAt(i + 1));
                            i += 2;
                        } else if (s.startsWith("\"\"\"", i)) {
                            sb.append("\"\"\"");
                            i += 3;
                            break;
                        } else {
                            put(sb, ch);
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

            put(sb, c);
            i++;
        }

        // trim() хвоста (начало уже не содержит пробела)
        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == ' ') sb.setLength(len - 1);

        // удаление package и всех import (они всегда в начале файла)
        String t = sb.toString();
        int pos = 0;
        while (true) {
            if (t.startsWith("package ", pos) || t.startsWith("import ", pos)) {
                int e = t.indexOf(';', pos);
                if (e < 0) {
                    pos = t.length();
                    break;
                }
                pos = e + 1;
                while (pos < t.length() && t.charAt(pos) == ' ') pos++;
            } else {
                break;
            }
        }
        return t.substring(pos).trim();
    }

    /** Копирует строковый/символьный литерал с учётом экранирования; возвращает новый индекс. */
    private static int copyLiteral(String s, int i, char quote, StringBuilder sb) {
        int n = s.length();
        sb.append(quote);
        i++;
        while (i < n) {
            char ch = s.charAt(i++);
            if (ch == '\\' && i < n) {
                put(sb, ch);
                put(sb, s.charAt(i++));
            } else if (ch == quote) {
                sb.append(ch);
                break;
            } else if (ch == '\n' || ch == '\r') {   // незакрытый литерал: защита
                put(sb, ch);
                break;
            } else {
                put(sb, ch);
            }
        }
        return i;
    }

    // ------------------------------------------------------------------
    // Расстояние Левенштейна с ограничением (полоса Укконена)
    // ------------------------------------------------------------------

    /** Быстрый фильтр: d правок меняют L1-расстояние гистограмм не более чем на 2d. */
    private static boolean histogramClose(int[] x, int[] y) {
        int sum = 0, limit = 2 * MAX_EDITS;
        for (int i = 0; i < 256; i++) {
            sum += Math.abs(x[i] - y[i]);
            if (sum > limit) return false;
        }
        return true;
    }

    /**
     * Возвращает расстояние Левенштейна, если оно <= max, иначе max + 1.
     * Время O(n * max).
     */
    static int levenshtein(char[] a, char[] b, int max) {
        final int inf = max + 1;
        if (a.length > b.length) {
            char[] t = a; a = b; b = t;
        }
        if (b.length - a.length > max) return inf;

        // общий префикс и суффикс не влияют на расстояние
        int start = 0;
        int endA = a.length, endB = b.length;
        while (start < endA && a[start] == b[start]) start++;
        while (endA > start && endB > start && a[endA - 1] == b[endB - 1]) {
            endA--;
            endB--;
        }
        int n = endA - start, m = endB - start;   // n <= m
        if (n == 0) return m <= max ? m : inf;

        int[] prev = new int[m + 2];
        int[] curr = new int[m + 2];

        for (int j = 0; j <= m; j++) {
            if (j <= max) prev[j] = j;
            else { prev[j] = inf; break; }
        }

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - max);
            int hi = Math.min(m, i + max);
            curr[lo - 1] = (lo == 1) ? i : inf;
            int rowMin = inf;
            char ca = a[start + i - 1];
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b[start + j - 1] ? 0 : 1);
                int del = prev[j] + 1;
                if (del < v) v = del;
                int ins = curr[j - 1] + 1;
                if (ins < v) v = ins;
                if (v > inf) v = inf;
                curr[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (hi < m) curr[hi + 1] = inf;
            if (rowMin >= inf) return inf;
            int[] t = prev; prev = curr; curr = t;
        }
        return Math.min(prev[m], inf);
    }
}