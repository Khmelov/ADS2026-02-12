package by.it.group510901.cheshun.lesson15;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

public class SourceScannerC {

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);
        if (!Files.exists(srcPath)) {
            System.err.println("Каталог не найден: " + src);
            return;
        }


        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<Path> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        List<int[]> hist = new ArrayList<>();

        for (Path p : javaFiles) {
            String raw = readFileRobust(p);
            if (raw == null) continue;
            if (raw.contains("@Test") || raw.contains("org.junit.Test")) continue;
            String processed = processText(raw);
            if (processed.isEmpty()) continue;
            paths.add(p);
            texts.add(processed);
            hist.add(buildHist(processed));
        }

        int n = paths.size();
        Map<Integer, List<Integer>> copies = new ConcurrentHashMap<>();

        IntStream.range(0, n).parallel().forEach(i -> {
            String ti = texts.get(i);
            int[] hi = hist.get(i);
            int lenI = ti.length();
            for (int j = i + 1; j < n; j++) {
                String tj = texts.get(j);
                int lenJ = tj.length();
                if (Math.abs(lenI - lenJ) >= 10) continue;

                int[] hj = hist.get(j);
                if (histLowerBound(hi, hj) >= 10) continue;

                if (levenshteinBounded(ti, tj, 10) < 10) {
                    copies.computeIfAbsent(i, k -> Collections.synchronizedList(new ArrayList<>())).add(j);
                    copies.computeIfAbsent(j, k -> Collections.synchronizedList(new ArrayList<>())).add(i);
                }
            }
        });

        // Сортировка вывода по пути
        List<Integer> keys = new ArrayList<>(copies.keySet());
        keys.sort(Comparator.comparing(i -> paths.get(i).toString()));

        StringBuilder sb = new StringBuilder();
        for (int i : keys) {
            sb.append(paths.get(i)).append('\n');
            List<Integer> lst = copies.get(i);
            lst.sort(Comparator.comparing(j -> paths.get(j).toString()));
            for (int j : lst) {
                sb.append(paths.get(j)).append('\n');
            }
        }
        System.out.print(sb);
    }

    // Гистограмма символов.
    private static int[] buildHist(String s) {
        int[] h = new int[65536];
        for (int i = 0; i < s.length(); i++) {
            h[s.charAt(i)]++;
        }
        return h;
    }

    /**
     * Нижняя граница расстояния Левенштейна по гистограммам:
     * L1-норма разности / 2.
     */
    private static int histLowerBound(int[] a, int[] b) {
        long diff = 0;
        for (int k = 0; k < a.length; k++) {
            diff += Math.abs(a[k] - b[k]);
        }
        return (int) (diff / 2);
    }

    /**
     * Чтение файла с обработкой MalformedInputException:
     * сначала строгий UTF-8, при ошибке — с заменой.
     */
    private static String readFileRobust(Path p) {
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(p);
        } catch (IOException e) {
            return null;
        }
        try {
            CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            return dec.decode(java.nio.ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE);
            try {
                return dec.decode(java.nio.ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException ex) {
                return null;
            }
        }
    }

    private static String processText(String text) {
        String s1 = removePackageAndImports(text);
        String s2 = removeComments(s1);
        StringBuilder sb = new StringBuilder(s2.length());
        for (int i = 0; i < s2.length(); i++) {
            char c = s2.charAt(i);
            sb.append(c < 33 ? ' ' : c);
        }
        return sb.toString().trim();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd < 0) lineEnd = n;
            int s = i;
            while (s < lineEnd && text.charAt(s) <= ' ') s++;
            boolean skip = false;
            if (s + 8 <= lineEnd && text.startsWith("package ", s)) skip = true;
            else if (s + 7 <= lineEnd && text.startsWith("import ", s)) skip = true;
            if (!skip) {
                out.append(text, i, lineEnd);
            }
            if (lineEnd < n) out.append('\n');
            i = lineEnd + 1;
            if (lineEnd == n) break;
        }
        return out.toString();
    }

    private static String removeComments(String s) {
        int n = s.length();
        StringBuilder out = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n) {
                char next = s.charAt(i + 1);
                if (next == '/') {
                    i += 2;
                    while (i < n && s.charAt(i) != '\n') i++;
                    if (i < n) { out.append('\n'); i++; }
                    continue;
                } else if (next == '*') {
                    i += 2;
                    while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                    i = Math.min(i + 2, n);
                    out.append(' ');
                    continue;
                }
            } else if (c == '"' || c == '\'') {
                char quote = c;
                out.append(c);
                i++;
                while (i < n) {
                    char cc = s.charAt(i);
                    out.append(cc);
                    if (cc == '\\' && i + 1 < n) {
                        out.append(s.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    i++;
                    if (cc == quote) break;
                }
                continue;
            }
            out.append(c);
            i++;
        }
        return out.toString();
    }

    /**
     * Левенштейн с ограничением limit: возвращает min(d, limit).
     * - обрезка общего префикса/суффикса,
     * - две строки памяти,
     * - лента шириной 2*limit+1,
     * - ранний выход по rowMin >= limit.
     */
    static int levenshteinBounded(String a, String b, int limit) {
        int n = a.length(), m = b.length();
        int start = 0;
        int minLen = Math.min(n, m);
        while (start < minLen && a.charAt(start) == b.charAt(start)) start++;
        int endA = n, endB = m;
        while (endA > start && endB > start
                && a.charAt(endA - 1) == b.charAt(endB - 1)) { endA--; endB--; }

        int na = endA - start;
        int nb = endB - start;
        if (na == 0) return Math.min(nb, limit);
        if (nb == 0) return Math.min(na, limit);

        String A = a.substring(start, endA);
        String B = b.substring(start, endB);

        if (A.length() > B.length()) { String t = A; A = B; B = t; }
        int lenA = A.length();
        int lenB = B.length();

        int[] prev = new int[lenA + 1];
        int[] cur = new int[lenA + 1];
        for (int j = 0; j <= lenA; j++) prev[j] = j;

        for (int i = 1; i <= lenB; i++) {
            cur[0] = i;
            char cb = B.charAt(i - 1);
            int rowMin = cur[0];
            int jFrom = Math.max(1, i - limit);
            int jTo = Math.min(lenA, i + limit);
            if (jFrom > 1) cur[jFrom - 1] = limit + 1;
            for (int j = jFrom; j <= jTo; j++) {
                int cost = (A.charAt(j - 1) == cb) ? 0 : 1;
                int v = Math.min(Math.min(cur[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (jTo < lenA) cur[jTo + 1] = limit + 1;
            if (rowMin >= limit) return limit;
            int[] tmp = prev; prev = cur; cur = tmp;
        }
        return Math.min(prev[lenA], limit);
    }
}