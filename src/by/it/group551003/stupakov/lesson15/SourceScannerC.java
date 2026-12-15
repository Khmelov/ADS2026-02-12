package by.it.group551003.stupakov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final CodingErrorAction ACTION = CodingErrorAction.REPLACE;

    private static final int K = 9;

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        TreeMap<String, String> texts = new TreeMap<>();

        for (Path file : listJavaFiles(root)) {
            String text = readText(file);
            if (text == null || isTest(text)) continue;

            texts.put(root.relativize(file).toString(), process(text));
        }

        int n = texts.size();
        String[] names = texts.keySet().toArray(new String[0]);
        String[] vals = texts.values().toArray(new String[0]);

        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) order[i] = i;
        Arrays.sort(order, Comparator.comparingInt(i -> vals[i].length()));

        List<TreeSet<Integer>> copies = new ArrayList<>();
        for (int i = 0; i < n; i++) copies.add(new TreeSet<>());

        for (int x = 0; x < n; x++) {
            int a = order[x];
            for (int y = x + 1; y < n; y++) {
                int b = order[y];
                if (vals[b].length() - vals[a].length() > K) break;
                if (close(vals[a], vals[b])) {
                    copies.get(a).add(b);
                    copies.get(b).add(a);
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (copies.get(i).isEmpty()) continue;
            out.append(names[i]).append('\n');
            for (int j : copies.get(i)) out.append(names[j]).append('\n');
            out.append('\n');
        }
        System.out.print(out);
    }

    private static List<Path> listJavaFiles(Path root) throws IOException {
        try (Stream<Path> stream = Files.walk(root)) {
            return stream.filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }
    }

    private static String readText(Path file) {
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(ACTION)
                    .onUnmappableCharacter(ACTION);
            return decoder.decode(ByteBuffer.wrap(Files.readAllBytes(file))).toString();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean isTest(String text) {
        return text.contains("@Test") || text.contains("org.junit.Test");
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            end = (end < 0) ? n : end + 1;
            int s = pos;
            while (s < end && text.charAt(s) < 33) s++;
            if (!text.startsWith("package ", s) && !text.startsWith("import ", s))
                sb.append(text, pos, end);
            pos = end;
        }
        return sb.toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (c == '"' || c == '\'') {
                String q = text.startsWith("\"\"\"", i) ? "\"\"\"" : String.valueOf(c);
                int j = i + q.length();
                while (j < n && !text.startsWith(q, j)) {
                    if (text.charAt(j) == '\\') j++;
                    j++;
                }
                j = Math.min(j + q.length(), n);
                sb.append(text, i, j);
                i = j;
            } else if (text.startsWith("//", i)) {
                while (i < n && text.charAt(i) != '\n') i++;
            } else if (text.startsWith("/*", i)) {
                int end = text.indexOf("*/", i + 2);
                i = (end < 0) ? n : end + 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static String process(String text) {
        text = removePackageAndImports(text);
        text = removeComments(text);
        text = collapseLow(text);
        return text.trim();
    }

    private static String collapseLow(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean space = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                if (!space) sb.append(' ');
                space = true;
            } else {
                sb.append(c);
                space = false;
            }
        }
        return sb.toString();
    }

    private static boolean close(String a, String b) {
        if (a.equals(b)) return true;
        int n = a.length(), m = b.length();
        if (Math.abs(n - m) > K) return false;

        final int INF = K + 1;
        int[] prev = new int[m + 2];
        int[] cur = new int[m + 2];
        for (int j = 0; j <= m; j++) prev[j] = Math.min(j, INF);

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - K);
            int hi = Math.min(m, i + K);
            cur[lo - 1] = (lo == 1) ? Math.min(i, INF) : INF;
            int min = cur[lo - 1];
            char ca = a.charAt(i - 1);

            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b.charAt(j - 1) ? 0 : 1);
                v = Math.min(v, Math.min(prev[j], cur[j - 1]) + 1);
                if (v > INF) v = INF;
                cur[j] = v;
                if (v < min) min = v;
            }
            if (hi < m) cur[hi + 1] = INF;
            if (min > K) return false;

            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m] <= K;
    }
}