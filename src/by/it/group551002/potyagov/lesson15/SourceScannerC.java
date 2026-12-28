package by.it.group551002.potyagov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

public class SourceScannerC {

    static final class Entry {
        final String path;
        final String text;
        final int len;
        final HashMap<Character, Integer> freq;

        Entry(String path, String text) {
            this.path = path;
            this.text = text;
            this.len = text.length();
            HashMap<Character, Integer> f = new HashMap<>();
            for (int i = 0; i < len; i++) f.merge(text.charAt(i), 1, Integer::sum);
            this.freq = f;
        }
    }

    static boolean isServiceLine(String line) {
        String t = line.trim();
        int cut = -1;
        if (t.startsWith("package")) cut = 7;
        else if (t.startsWith("import")) cut = 6;
        if (cut < 0) return false;
        return t.length() == cut || !Character.isJavaIdentifierPart(t.charAt(cut));
    }

    static String stripServiceLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            int nl = text.indexOf('\n', i);
            int end = nl < 0 ? text.length() : nl + 1;
            if (!isServiceLine(text.substring(i, end))) sb.append(text, i, end);
            i = end;
        }
        return sb.toString();
    }

    static String stripComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int state = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            switch (state) {
                case 0 -> {
                    if (c == '"') {
                        state = 1;
                        sb.append(c);
                    } else if (c == '\'') {
                        state = 2;
                        sb.append(c);
                    } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                        state = 4;
                        i++;
                    } else {
                        sb.append(c);
                    }
                }
                case 1 -> {
                    sb.append(c);
                    if (c == '\\') {
                        if (i + 1 < n) sb.append(text.charAt(++i));
                    } else if (c == '"') {
                        state = 0;
                    }
                }
                case 2 -> {
                    sb.append(c);
                    if (c == '\\') {
                        if (i + 1 < n) sb.append(text.charAt(++i));
                    } else if (c == '\'') {
                        state = 0;
                    }
                }
                case 3 -> {
                    if (c == '\n') {
                        state = 0;
                        sb.append(c);
                    }
                }
                case 4 -> {
                    if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                        state = 0;
                        i++;
                    }
                }
                default -> {
                }
            }
        }
        return sb.toString();
    }

    static String normalize(String text) {
        String s = stripComments(stripServiceLines(text));
        StringBuilder sb = new StringBuilder(s.length());
        boolean pending = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                pending = true;
            } else {
                if (pending && sb.length() > 0) sb.append(' ');
                pending = false;
                sb.append(c);
            }
        }
        return sb.toString();
    }

    static int excessOverLimit(Entry a, Entry b, int limit) {
        int sum = 0;
        for (Map.Entry<Character, Integer> e : a.freq.entrySet()) {
            Integer other = b.freq.get(e.getKey());
            int d = e.getValue() - (other == null ? 0 : other);
            if (d > 0) {
                sum += d;
                if (sum > limit) return sum;
            }
        }
        return sum;
    }

    static int editDistanceWithinLimit(String a, String b, int limit) {
        int n = a.length();
        int m = b.length();
        if (n > m) {
            String t = a;
            a = b;
            b = t;
            int t2 = n;
            n = m;
            m = t2;
        }
        int big = limit + 1;
        if (m - n > limit) return big;
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;
        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - limit);
            int hi = Math.min(m, i + limit);
            if (i + limit <= m) prev[i + limit] = big;
            if (lo == 1) cur[0] = i;
            else cur[lo - 1] = big;
            char ca = a.charAt(i - 1);
            int rowMin = big;
            for (int j = lo; j <= hi; j++) {
                int v = Math.min(cur[j - 1] + 1, prev[j] + 1);
                int diag = prev[j - 1];
                if (ca != b.charAt(j - 1)) diag++;
                if (diag < v) v = diag;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (rowMin > limit) return big;
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        return prev[m];
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        if (!Files.isDirectory(root)) return;
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }
        List<Entry> entries = new ArrayList<>(files.size());
        for (Path file : files) {
            String text;
            try {
                text = Files.readString(file, StandardCharsets.UTF_8);
            } catch (IOException e) {
                continue;
            }
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;
            entries.add(new Entry(root.relativize(file).toString(), normalize(text)));
        }
        entries.sort((x, y) -> x.len != y.len ? x.len - y.len : x.path.compareTo(y.path));
        Map<String, TreeSet<String>> copies = new TreeMap<>();
        int limit = 9;
        int n = entries.size();
        for (int i = 0; i < n; i++) {
            Entry a = entries.get(i);
            for (int j = i + 1; j < n && entries.get(j).len - a.len <= limit; j++) {
                Entry b = entries.get(j);
                if (excessOverLimit(a, b, limit) > limit) continue;
                boolean same = a.text.equals(b.text);
                boolean copy = same;
                if (!same) {
                    int p = 0;
                    int bound = Math.min(a.len, b.len);
                    while (p < bound && a.text.charAt(p) == b.text.charAt(p)) p++;
                    int ea = a.len;
                    int eb = b.len;
                    while (ea > p && eb > p && a.text.charAt(ea - 1) == b.text.charAt(eb - 1)) {
                        ea--;
                        eb--;
                    }
                    if (Math.abs((ea - p) - (eb - p)) <= limit
                            && editDistanceWithinLimit(a.text.substring(p, ea), b.text.substring(p, eb), limit) <= limit) {
                        copy = true;
                    }
                }
                if (copy) {
                    copies.computeIfAbsent(a.path, k -> new TreeSet<>()).add(b.path);
                    copies.computeIfAbsent(b.path, k -> new TreeSet<>()).add(a.path);
                }
            }
        }
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, TreeSet<String>> e : copies.entrySet()) {
            out.append(e.getKey()).append('\n');
            for (String copy : e.getValue()) out.append(copy).append('\n');
        }
        System.out.print(out);
    }
}