package by.it.group510901.hammoudi.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int LIMIT = 9; // копия: число правок < 10

    private record Source(String path, String text) {
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p)).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        List<Source> sources = files.parallelStream()
                .map(p -> load(root, p))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Source::path))
                .toList();

        printCopies(sources);
    }

    private static Source load(Path root, Path file) {
        String text = read(file);
        if (text == null || text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }
        String result = toLine(removeHeader(removeComments(text)));
        return new Source(root.relativize(file).toString(), result);
    }

    private static void printCopies(List<Source> sources) {
        // одинаковые тексты сравниваем только один раз
        Map<String, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < sources.size(); i++) {
            groups.computeIfAbsent(sources.get(i).text(), k -> new ArrayList<>()).add(i);
        }
        String[] texts = groups.keySet().toArray(String[]::new);
        Arrays.sort(texts, Comparator.comparingInt(String::length));
        int[][] histograms = Arrays.stream(texts).parallel()
                .map(SourceScannerC::histogram)
                .toArray(int[][]::new);

        Queue<int[]> similar = new ConcurrentLinkedQueue<>();
        IntStream.range(0, texts.length).parallel().forEach(i -> {
            for (int j = i + 1; j < texts.length
                    && texts[j].length() - texts[i].length() <= LIMIT; j++) {
                if (mayBeClose(histograms[i], histograms[j]) && isCopy(texts[i], texts[j])) {
                    similar.add(new int[]{i, j});
                }
            }
        });

        Map<Integer, Set<Integer>> copies = new TreeMap<>();
        for (List<Integer> group : groups.values()) {
            link(copies, group, group);
        }
        for (int[] pair : similar) {
            List<Integer> first = groups.get(texts[pair[0]]);
            List<Integer> second = groups.get(texts[pair[1]]);
            link(copies, first, second);
            link(copies, second, first);
        }

        StringBuilder out = new StringBuilder();
        copies.forEach((file, others) -> {
            out.append(sources.get(file).path()).append('\n');
            for (int other : others) {
                out.append(sources.get(other).path()).append('\n');
            }
        });
        System.out.print(out);
    }

    private static void link(Map<Integer, Set<Integer>> copies, List<Integer> from, List<Integer> to) {
        for (int a : from) {
            for (int b : to) {
                if (a != b) copies.computeIfAbsent(a, k -> new TreeSet<>()).add(b);
            }
        }
    }

    private static int[] histogram(String s) {
        int[] h = new int[64];
        for (int i = 0; i < s.length(); i++) h[s.charAt(i) & 63]++;
        return h;
    }

    // быстрый отсев: расстояние не меньше, чем разница в количестве символов
    private static boolean mayBeClose(int[] a, int[] b) {
        int more = 0;
        int less = 0;
        for (int i = 0; i < a.length; i++) {
            int d = a[i] - b[i];
            if (d > 0) more += d;
            else less -= d;
        }
        return more <= LIMIT && less <= LIMIT;
    }

    // Левенштейн только в полосе шириной 2*LIMIT+1: O(n * LIMIT), a не длиннее b
    private static boolean isCopy(String a, String b) {
        int start = 0;
        int endA = a.length();
        int endB = b.length();
        while (start < endA && a.charAt(start) == b.charAt(start)) start++;
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }
        int n = endA - start;
        int m = endB - start;
        if (m <= LIMIT) return true;

        int inf = LIMIT + 1;
        int width = 2 * LIMIT + 1;
        int[] prev = new int[width + 2];
        int[] cur = new int[width + 2];
        Arrays.fill(prev, inf);
        Arrays.fill(cur, inf);
        for (int d = 0; d <= LIMIT; d++) prev[d + LIMIT + 1] = d; // d = j - i

        for (int i = 1; i <= n; i++) {
            int best = inf;
            for (int k = 1; k <= width; k++) {
                int j = i + k - LIMIT - 1;
                int value = inf;
                if (j == 0) {
                    value = i;
                } else if (j > 0 && j <= m) {
                    int cost = a.charAt(start + i - 1) == b.charAt(start + j - 1) ? 0 : 1;
                    value = Math.min(prev[k] + cost, Math.min(prev[k + 1], cur[k - 1]) + 1);
                }
                cur[k] = Math.min(value, inf);
                best = Math.min(best, cur[k]);
            }
            if (best > LIMIT) return false;
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m - n + LIMIT + 1] <= LIMIT;
    }

    // все последовательности символов с кодом < 33 заменяются одним пробелом, затем trim()
    private static String toLine(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean space = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                space = true;
            } else {
                if (space) sb.append(' ');
                space = false;
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    // MalformedInputException: если файл не в UTF-8, читаем его как windows-1251
    private static String read(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            try {
                return StandardCharsets.UTF_8.newDecoder()
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
            } catch (CharacterCodingException e) {
                return new String(bytes, Charset.forName("windows-1251"));
            }
        } catch (IOException e) {
            System.err.println("Cannot read " + file + ": " + e.getMessage());
            return null;
        }
    }

    // удаляет комментарии за O(n), не трогая строки, символы и текстовые блоки
    private static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (s.startsWith("//", i)) {
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
            } else if (s.startsWith("/*", i)) {
                int close = s.indexOf("*/", i + 2);
                i = close < 0 ? n : close + 2;
            } else if (c == '"' || c == '\'') {
                String quote = s.startsWith("\"\"\"", i) ? "\"\"\"" : String.valueOf(c);
                int j = i + quote.length();
                while (j < n && !s.startsWith(quote, j)) {
                    j += s.charAt(j) == '\\' ? 2 : 1;
                }
                j = Math.min(n, j + quote.length());
                sb.append(s, i, j);
                i = j;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // удаляет package и import за O(n)
    private static String removeHeader(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            int newline = text.indexOf('\n', start);
            int end = newline < 0 ? text.length() : newline + 1;
            int pos = start;
            while (true) {
                int p = pos;
                while (p < end && text.charAt(p) < 33) p++;
                if (p >= end || (!text.startsWith("package ", p) && !text.startsWith("import ", p))) break;
                int semicolon = p;
                while (semicolon < end && text.charAt(semicolon) != ';') semicolon++;
                pos = semicolon < end ? semicolon + 1 : end;
            }
            // если после import в строке остался только перевод строки, строка удаляется целиком
            boolean removed = pos > start;
            int rest = pos;
            while (rest < end && text.charAt(rest) < 33) rest++;
            if (!removed || rest < end) sb.append(text, pos, end);
            start = end;
        }
        return sb.toString();
    }
}
