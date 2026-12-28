package by.it.group551002.zolotenkov.lesson15;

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
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;

public class SourceScannerC {


    private static final String TEST_ANNOTATION = "@" + "Test";
    private static final String JUNIT_TEST = "org.junit." + "Test";

    private static final int LIMIT = 10;
    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        if (Files.isDirectory(root)) {
            try (Stream<Path> walk = Files.walk(root)) {
                walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                        .forEach(files::add);
            }
        }

        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (Path file : files) {
            String text = read(file);
            if (text.contains(TEST_ANNOTATION) || text.contains(JUNIT_TEST)) continue;

            text = removePackageAndImports(text);
            text = removeComments(text);
            text = collapseWhitespace(text);
            paths.add(root.relativize(file).toString());
            texts.add(text);
        }

        int n = paths.size();

        Integer[] byLength = new Integer[n];
        for (int i = 0; i < n; i++) byLength[i] = i;
        java.util.Arrays.sort(byLength, (a, b) -> Integer.compare(texts.get(a).length(), texts.get(b).length()));

        List<TreeSet<String>> copies = new ArrayList<>();
        for (int i = 0; i < n; i++) copies.add(new TreeSet<>());

        for (int x = 0; x < n; x++) {
            int i = byLength[x];
            String a = texts.get(i);
            for (int y = x + 1; y < n; y++) {
                int j = byLength[y];
                String b = texts.get(j);
                if (b.length() - a.length() >= LIMIT) break;
                if (distanceBelowLimit(a, b) < LIMIT) {
                    copies.get(i).add(paths.get(j));
                    copies.get(j).add(paths.get(i));
                }
            }
        }

        TreeSet<String> sortedPaths = new TreeSet<>(paths);
        StringBuilder out = new StringBuilder();
        for (String p : sortedPaths) {
            TreeSet<String> c = copies.get(paths.indexOf(p));
            if (c.isEmpty()) continue;
            out.append(p).append('\n');
            for (String copy : c) out.append(copy).append('\n');
        }
        System.out.print(out);
    }


    static int distanceBelowLimit(String s1, String s2) {
        if (s1.equals(s2)) return 0;
        String a = s1.length() >= s2.length() ? s1 : s2;
        String b = s1.length() >= s2.length() ? s2 : s1;
        int n = a.length();
        int m = b.length();
        if (n - m >= LIMIT) return LIMIT;
        if (m == 0) return Math.min(n, LIMIT);

        int w = LIMIT - 1;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = Math.min(j, LIMIT);

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - w);
            int hi = Math.min(m, i + w);
            cur[lo - 1] = (lo == 1) ? Math.min(i, LIMIT) : LIMIT;
            int rowMin = cur[lo - 1];
            char ca = a.charAt(i - 1);
            for (int j = lo; j <= hi; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                int v = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + cost);
                if (v > LIMIT) v = LIMIT;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (hi < m) cur[hi + 1] = LIMIT;
            if (rowMin >= LIMIT) return LIMIT;
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m];
    }

    private static String read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, Charset.forName("windows-1251"));
        }
    }

    private static String removePackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            int nl = text.indexOf('\n', i);
            int end = (nl < 0) ? n : nl + 1;
            int s = i;
            while (s < end && text.charAt(s) < 33) s++;
            if (!startsWithWord(text, s, end, "package") && !startsWithWord(text, s, end, "import")) {
                sb.append(text, i, end);
            }
            i = end;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String text, int s, int end, String word) {
        int after = s + word.length();
        return after < end && text.startsWith(word, s) && text.charAt(after) < 33;
    }

    private static String removeComments(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = t.charAt(i);
            if (c == '/' && i + 1 < n && t.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && t.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && t.charAt(i + 1) == '*') {
                i += 2;
                while (i < n && !(t.charAt(i) == '*' && i + 1 < n && t.charAt(i + 1) == '/')) i++;
                i += 2;
            } else if (t.startsWith("\"\"\"", i)) {
                sb.append("\"\"\"");
                i += 3;
                while (i < n && !t.startsWith("\"\"\"", i)) {
                    char d = t.charAt(i++);
                    sb.append(d);
                    if (d == '\\' && i < n) sb.append(t.charAt(i++));
                }
                if (i < n) {
                    sb.append("\"\"\"");
                    i += 3;
                }
            } else if (c == '"' || c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = t.charAt(i++);
                    sb.append(d);
                    if (d == '\\' && i < n) {
                        sb.append(t.charAt(i++));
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

    private static String collapseWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!space) sb.append(' ');
                space = true;
            } else {
                sb.append(c);
                space = false;
            }
        }
        return sb.toString().trim();
    }
}