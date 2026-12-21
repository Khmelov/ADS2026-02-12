package by.it.group551004.dovgash.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class SourceScannerC {

    private static final int MAX_EDITS = 9;
    private static final int HIST_SIZE = 128;

    private static class Doc {
        final String path;
        final String text;
        final int[] hist;

        Doc(String path, String text) {
            this.path = path;
            this.text = text;
            this.hist = new int[HIST_SIZE];
            for (int i = 0; i < text.length(); i++) {
                hist[text.charAt(i) & (HIST_SIZE - 1)]++;
            }
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        List<Doc> docs = files.parallelStream()
                .map(file -> process(root, file))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing((Doc d) -> d.path))
                .collect(Collectors.toList());
        int n = docs.size();

        long[] keys = new long[n];
        for (int i = 0; i < n; i++) {
            keys[i] = ((long) docs.get(i).text.length() << 32) | i;
        }
        Arrays.sort(keys);
        int[] order = new int[n];
        int[] lens = new int[n];
        for (int p = 0; p < n; p++) {
            order[p] = (int) keys[p];
            lens[p] = (int) (keys[p] >>> 32);
        }

        int[][] found = new int[n][];
        IntStream.range(0, n).parallel().forEach(p -> {
            Doc a = docs.get(order[p]);
            int[] buf = new int[4];
            int cnt = 0;
            for (int q = p + 1; q < n && lens[q] - lens[p] <= MAX_EDITS; q++) {
                Doc b = docs.get(order[q]);
                if (!histogramsClose(a.hist, b.hist)) {
                    continue;
                }
                if (a.text.equals(b.text) || withinEdits(a.text, b.text, MAX_EDITS)) {
                    if (cnt == buf.length) {
                        buf = Arrays.copyOf(buf, cnt * 2);
                    }
                    buf[cnt++] = order[q];
                }
            }
            found[p] = Arrays.copyOf(buf, cnt);
        });

        List<List<Integer>> copies = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            copies.add(new ArrayList<>());
        }
        for (int p = 0; p < n; p++) {
            int a = order[p];
            for (int b : found[p]) {
                copies.get(a).add(b);
                copies.get(b).add(a);
            }
        }

        StringBuilder out = new StringBuilder();
        String nl = System.lineSeparator();
        for (int i = 0; i < n; i++) {
            List<Integer> list = copies.get(i);
            if (list.isEmpty()) {
                continue;
            }
            list.sort(null);
            out.append(docs.get(i).path).append(nl);
            for (int j : list) {
                out.append(docs.get(j).path).append(nl);
            }
            out.append(nl);
        }
        System.out.print(out);
        System.out.flush();
    }

    private static Doc process(Path root, Path file) {
        String text;
        try {
            text = readText(file);
        } catch (IOException e) {
            return null;
        }

        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }

        text = removeComments(text);
        text = removeHeaderLines(text);
        text = collapseAndTrim(text);
        return new Doc(root.relativize(file).toString(), text);
    }

    private static String readText(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            Charset fallback;
            try {
                fallback = Charset.forName("windows-1251");
            } catch (RuntimeException ex) {
                fallback = StandardCharsets.ISO_8859_1;
            }
            return new String(bytes, fallback);
        }
    }

    private static String removeComments(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = t.charAt(i);
            char next = i + 1 < n ? t.charAt(i + 1) : '\0';
            if (c == '/' && next == '/') {
                i += 2;
                while (i < n && t.charAt(i) != '\n' && t.charAt(i) != '\r') {
                    i++;
                }
            } else if (c == '/' && next == '*') {
                i += 2;
                while (i < n && !(t.charAt(i) == '*' && i + 1 < n && t.charAt(i + 1) == '/')) {
                    i++;
                }
                i = Math.min(n, i + 2);
                sb.append(' ');
            } else if (c == '"' && t.startsWith("\"\"\"", i)) {
                int end = skipTextBlock(t, i);
                sb.append(t, i, end);
                i = end;
            } else if (c == '"' || c == '\'') {
                int end = skipQuoted(t, i, c);
                sb.append(t, i, end);
                i = end;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static int skipQuoted(String t, int start, char quote) {
        int n = t.length();
        int j = start + 1;
        while (j < n) {
            char d = t.charAt(j);
            if (d == '\\') {
                j += 2;
            } else if (d == quote) {
                return j + 1;
            } else if (d == '\n') {
                return j;
            } else {
                j++;
            }
        }
        return n;
    }

    private static int skipTextBlock(String t, int start) {
        int n = t.length();
        int j = start + 3;
        while (j < n) {
            char d = t.charAt(j);
            if (d == '\\') {
                j += 2;
            } else if (d == '"' && t.startsWith("\"\"\"", j)) {
                return j + 3;
            } else {
                j++;
            }
        }
        return n;
    }

    private static String removeHeaderLines(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int lineStart = 0;
        while (lineStart < n) {
            int lineEnd = lineStart;
            while (lineEnd < n && text.charAt(lineEnd) != '\n') {
                lineEnd++;
            }
            if (lineEnd < n) {
                lineEnd++;
            }
            if (!isHeaderLine(text, lineStart, lineEnd)) {
                sb.append(text, lineStart, lineEnd);
            }
            lineStart = lineEnd;
        }
        return sb.toString();
    }

    private static boolean isHeaderLine(String text, int from, int to) {
        int i = from;
        while (i < to && text.charAt(i) < 33) {
            i++;
        }
        return startsWithWord(text, i, to, "package")
                || startsWithWord(text, i, to, "import");
    }

    private static boolean startsWithWord(String text, int i, int to, String word) {
        int end = i + word.length();
        if (end > to || !text.startsWith(word, i)) {
            return false;
        }
        return end == to || text.charAt(end) < 33;
    }

    private static String collapseAndTrim(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        boolean pendingSpace = false;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                pendingSpace = true;
            } else {
                if (pendingSpace && sb.length() > 0) {
                    sb.append(' ');
                }
                pendingSpace = false;
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean histogramsClose(int[] h1, int[] h2) {
        int limit = 2 * MAX_EDITS;
        int sum = 0;
        for (int i = 0; i < HIST_SIZE; i++) {
            int d = h1[i] - h2[i];
            sum += d < 0 ? -d : d;
            if (sum > limit) {
                return false;
            }
        }
        return true;
    }

    private static boolean withinEdits(String a, String b, int k) {
        if (a.length() > b.length()) {
            String tmp = a;
            a = b;
            b = tmp;
        }
        int n = a.length();
        int m = b.length();
        if (m - n > k) {
            return false;
        }

        int s = 0;
        while (s < n && a.charAt(s) == b.charAt(s)) {
            s++;
        }
        int ea = n;
        int eb = m;
        while (ea > s && eb > s && a.charAt(ea - 1) == b.charAt(eb - 1)) {
            ea--;
            eb--;
        }
        n = ea - s;
        m = eb - s;
        if (n == 0) {
            return m <= k;
        }

        final int inf = k + 1;
        int[] prev = new int[m + 2];
        int[] cur = new int[m + 2];
        for (int j = 0; j <= Math.min(m, k); j++) {
            prev[j] = j;
        }
        if (k + 1 <= m) {
            prev[k + 1] = inf;
        }

        for (int i = 1; i <= n; i++) {
            char ca = a.charAt(s + i - 1);
            int lo = Math.max(1, i - k);
            int hi = Math.min(m, i + k);

            int rowMin = inf;
            if (lo == 1) {
                cur[0] = i;
                rowMin = Math.min(rowMin, i);
            } else {
                cur[lo - 1] = inf;
            }
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ca == b.charAt(s + j - 1) ? 0 : 1);
                int t = prev[j] + 1;
                if (t < v) {
                    v = t;
                }
                t = cur[j - 1] + 1;
                if (t < v) {
                    v = t;
                }
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (rowMin > k) {
                return false;
            }
            if (hi < m) {
                cur[hi + 1] = inf;
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return prev[m] <= k;
    }
}