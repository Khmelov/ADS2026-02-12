package by.it.group551002.liashkevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class SourceScannerC {

    private static final int THRESHOLD = 10;
    private static final int MAX_DIST = THRESHOLD - 1;

    private static final class Item {
        final String path;
        final char[] text;

        Item(String path, char[] text) {
            this.path = path;
            this.text = text;
        }
    }

    private static StringBuilder removePackageAndImports(String content) {
        int len = content.length();
        StringBuilder sb = new StringBuilder(len);
        int lineStart = 0;
        for (int i = 0; i <= len; i++) {
            if (i == len || content.charAt(i) == '\n') {
                int idx = lineStart;
                while (idx < i && content.charAt(idx) <= ' ') idx++;
                boolean skip = false;
                if (i - idx >= 8 && content.startsWith("package", idx) && content.charAt(idx + 7) <= ' ')
                    skip = true;
                if (i - idx >= 7 && content.startsWith("import", idx) && content.charAt(idx + 6) <= ' ')
                    skip = true;
                if (!skip) {
                    sb.append(content, lineStart, i);
                    if (i < len) sb.append('\n');
                }
                lineStart = i + 1;
            }
        }
        return sb;
    }

    private static StringBuilder removeComments(CharSequence s) {
        int n = s.length();
        StringBuilder out = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n') i++;
            }
            else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) {
                    if (s.charAt(i) == '\n') out.append('\n');
                    i++;
                }
                i = Math.min(n, i + 2);
            }
            else if (c == '"' && i + 2 < n && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                out.append("\"\"\"");
                i += 3;
                while (i < n && !(s.charAt(i) == '"' && i + 2 < n
                        && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"')) {
                    if (s.charAt(i) == '\\' && i + 1 < n) out.append(s.charAt(i++));
                    out.append(s.charAt(i++));
                }
                if (i < n) {
                    out.append("\"\"\"");
                    i += 3;
                }
            }
            else if (c == '"' || c == '\'') {
                out.append(c);
                i++;
                while (i < n && s.charAt(i) != c && s.charAt(i) != '\n') {
                    if (s.charAt(i) == '\\' && i + 1 < n) out.append(s.charAt(i++));
                    out.append(s.charAt(i++));
                }
                if (i < n && s.charAt(i) == c) {
                    out.append(c);
                    i++;
                }
            }
            else {
                out.append(c);
                i++;
            }
        }
        return out;
    }

    private static char[] collapseAndTrim(CharSequence s) {
        int n = s.length();
        char[] buf = new char[n];
        int len = 0;
        boolean pendingSpace = false;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 33) {
                pendingSpace = true;
            } else {
                if (pendingSpace && len > 0) buf[len++] = ' ';
                pendingSpace = false;
                buf[len++] = c;
            }
        }
        return Arrays.copyOf(buf, len);
    }

    private static Item process(Path root, Path file) {
        String content;
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            content = decoder.decode(ByteBuffer.wrap(Files.readAllBytes(file))).toString();
        }
        catch (IOException e) {
            return null;
        }
        if (content.contains("@Test") || content.contains("org.junit.Test"))
            return null;
        StringBuilder sb = removePackageAndImports(content);
        sb = removeComments(sb);
        return new Item(root.relativize(file).toString(), collapseAndTrim(sb));
    }

    private static int distanceUpTo(char[] a, char[] b, int k, int[] prev, int[] cur) {
        int la = a.length, lb = b.length;
        if (Math.abs(la - lb) > k)
            return k + 1;
        int start = 0;
        int minLen = Math.min(la, lb);
        while (start < minLen && a[start] == b[start]) start++;
        int endA = la, endB = lb;
        while (endA > start && endB > start && a[endA - 1] == b[endB - 1]) {
            endA--;
            endB--;
        }
        int n = endA - start;
        int m = endB - start;
        if (n == 0)
            return m <= k ? m : k + 1;
        if (m == 0)
            return n <= k ? n : k + 1;
        final int INF = k + 1;
        int hi0 = Math.min(m, k);
        for (int j = 0; j <= hi0; j++) prev[j] = j;
        if (hi0 + 1 <= m) prev[hi0 + 1] = INF;
        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - k);
            int hi = Math.min(m, i + k);
            cur[lo - 1] = (lo == 1) ? i : INF;
            int rowMin = cur[lo - 1];
            char ca = a[start + i - 1];
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b[start + j - 1] ? 0 : 1);
                int del = prev[j] + 1;
                if (del < v) v = del;
                int ins = cur[j - 1] + 1;
                if (ins < v) v = ins;
                if (v > INF) v = INF;
                cur[j] = v;
                if (v < rowMin) rowMin = v;
            }
            if (rowMin > k) return k + 1;
            if (hi + 1 <= m) cur[hi + 1] = INF;
            int[] t = prev;
            prev = cur;
            cur = t;
        }
        int res = prev[m];
        return res <= k ? res : k + 1;
    }

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        final Path root = Paths.get(src);
        if (!Files.isDirectory(root))
            return;
        final List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.getFileName().toString().endsWith(".java")) files.add(file);
                return FileVisitResult.CONTINUE;
            }
            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });
        List<Item> items = new ArrayList<>();
        for (Path p : files) {
            Item it = process(root, p);
            if (it != null) items.add(it);
        }
        items.sort(Comparator.comparingInt((Item x) -> x.text.length).thenComparing(x -> x.path));
        int n = items.size();
        List<List<String>> copies = new ArrayList<>(n);
        for (int i = 0; i < n; i++) copies.add(new ArrayList<String>());
        int maxLen = 0;
        for (Item it : items) maxLen = Math.max(maxLen, it.text.length);
        int[] bufA = new int[maxLen + 2];
        int[] bufB = new int[maxLen + 2];
        for (int i = 0; i < n; i++) {
            Item a = items.get(i);
            for (int j = i + 1; j < n; j++) {
                Item b = items.get(j);
                if (b.text.length - a.text.length > MAX_DIST) break; // дальше только длиннее
                if (distanceUpTo(a.text, b.text, MAX_DIST, bufA, bufB) <= MAX_DIST) {
                    copies.get(i).add(b.path);
                    copies.get(j).add(a.path);
                }
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < n; i++)
            if (!copies.get(i).isEmpty()) order.add(i);
        final List<Item> fItems = items;
        order.sort(Comparator.comparing(x -> fItems.get(x).path));
        StringBuilder out = new StringBuilder();
        for (int idx : order) {
            out.append(items.get(idx).path).append('\n');
            List<String> list = copies.get(idx);
            Collections.sort(list);
            for (String s : list) out.append(s).append('\n');
        }
        System.out.print(out);
    }
}