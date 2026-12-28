package by.it.group551003.hirzhon.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int COPY_LIMIT = 10;

    private static final class TextGroup {
        final String text;
        final int[] freq;
        final List<String> paths;

        TextGroup(String text, List<String> paths) {
            this.text = text;
            this.paths = paths;
            this.freq = buildHistogram(text);
        }
    }

    private static int[] buildHistogram(String s) {
        int[] hist = new int[129];
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            hist[c < 128 ? c : 128]++;
        }
        return hist;
    }

    private static boolean histogramClose(int[] a, int[] b) {
        int diff = 0;
        int maxAllowed = (COPY_LIMIT - 1) * 2;
        for (int i = 0; i < 129; i++) {
            int d = a[i] - b[i];
            diff += d >= 0 ? d : -d;
            if (diff > maxAllowed) return false;
        }
        return true;
    }

    private static int boundedLevenshtein(String s1, String s2, int maxDist) {
        int n = s1.length();
        int m = s2.length();
        if (Math.abs(n - m) > maxDist) return maxDist + 1;
        if (n == 0) return m;
        if (m == 0) return n;

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        int inf = maxDist + 1;

        for (int j = 0; j <= Math.min(m, maxDist); j++) {
            prev[j] = j;
        }
        for (int j = maxDist + 1; j <= m; j++) {
            prev[j] = inf;
        }

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - maxDist);
            int hi = Math.min(m, i + maxDist);

            if (lo > 1) curr[lo - 1] = inf;
            curr[0] = i;

            int rowBest = inf;
            char c1 = s1.charAt(i - 1);
            for (int j = lo; j <= hi; j++) {
                int cost = (c1 == s2.charAt(j - 1)) ? 0 : 1;
                int sub = prev[j - 1] + cost;
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int best = sub < del ? sub : del;
                if (ins < best) best = ins;
                curr[j] = best;
                if (best < rowBest) rowBest = best;
            }
            if (hi < m) curr[hi + 1] = inf;
            if (rowBest > maxDist) return inf;
            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }
        return prev[m];
    }

    private static String decodeFile(Path p) throws IOException {
        byte[] raw = Files.readAllBytes(p);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(raw)).toString();
    }

    private static String stripComments(String src) {
        int n = src.length();
        StringBuilder out = new StringBuilder(n);
        boolean lineCom = false;
        boolean blockCom = false;
        boolean strLit = false;
        boolean chrLit = false;

        for (int i = 0; i < n; i++) {
            char c = src.charAt(i);
            char nxt = (i + 1 < n) ? src.charAt(i + 1) : 0;

            if (lineCom) {
                if (c == '\n') {
                    lineCom = false;
                    out.append(c);
                }
            } else if (blockCom) {
                if (c == '*' && nxt == '/') {
                    blockCom = false;
                    i++;
                }
            } else if (strLit) {
                out.append(c);
                if (c == '\\' && i + 1 < n) {
                    out.append(nxt);
                    i++;
                } else if (c == '"') {
                    strLit = false;
                }
            } else if (chrLit) {
                out.append(c);
                if (c == '\\' && i + 1 < n) {
                    out.append(nxt);
                    i++;
                } else if (c == '\'') {
                    chrLit = false;
                }
            } else {
                if (c == '/' && nxt == '/') {
                    lineCom = true;
                    i++;
                } else if (c == '/' && nxt == '*') {
                    blockCom = true;
                    i++;
                } else if (c == '"') {
                    strLit = true;
                    out.append(c);
                } else if (c == '\'') {
                    chrLit = true;
                    out.append(c);
                } else {
                    out.append(c);
                }
            }
        }
        return out.toString();
    }

    private static boolean startsWithWord(String text, int offset, int limit, String word) {
        return offset + word.length() <= limit && text.regionMatches(offset, word, 0, word.length());
    }

    private static String normalizeText(String raw) {
        String withoutComments = stripComments(raw);
        int n = withoutComments.length();
        StringBuilder normalized = new StringBuilder(n);
        boolean pendingSpace = false;

        int lineStart = 0;
        for (int i = 0; i <= n; i++) {
            if (i == n || withoutComments.charAt(i) == '\n') {
                int lineEnd = i;
                int p = lineStart;
                while (p < lineEnd && withoutComments.charAt(p) <= ' ') {
                    p++;
                }
                boolean skip = startsWithWord(withoutComments, p, lineEnd, "package ")
                        || startsWithWord(withoutComments, p, lineEnd, "package\t")
                        || startsWithWord(withoutComments, p, lineEnd, "import ")
                        || startsWithWord(withoutComments, p, lineEnd, "import\t");

                if (!skip) {
                    for (int k = lineStart; k < lineEnd; k++) {
                        char ch = withoutComments.charAt(k);
                        if (ch < 33) {
                            if (normalized.length() > 0) pendingSpace = true;
                        } else {
                            if (pendingSpace) {
                                normalized.append(' ');
                                pendingSpace = false;
                            }
                            normalized.append(ch);
                        }
                    }
                    if (normalized.length() > 0) pendingSpace = true;
                }
                lineStart = i + 1;
            }
        }
        return normalized.toString().trim();
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        Map<String, List<String>> exactBuckets = new HashMap<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String raw = decodeFile(p);
                            if (raw.contains("@Test") || raw.contains("org.junit.Test")) return;
                            String norm = normalizeText(raw);
                            String rel = root.relativize(p).toString();
                            exactBuckets.computeIfAbsent(norm, k -> new ArrayList<>()).add(rel);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }

        List<TextGroup> groups = new ArrayList<>(exactBuckets.size());
        for (Map.Entry<String, List<String>> entry : exactBuckets.entrySet()) {
            groups.add(new TextGroup(entry.getKey(), entry.getValue()));
        }
        groups.sort(Comparator.comparingInt(g -> g.text.length()));

        Map<String, TreeSet<String>> copies = new TreeMap<>();

        for (TextGroup g : groups) {
            if (g.paths.size() > 1) {
                for (String a : g.paths) {
                    TreeSet<String> set = copies.computeIfAbsent(a, k -> new TreeSet<>());
                    for (String b : g.paths) {
                        if (!a.equals(b)) set.add(b);
                    }
                }
            }
        }

        int gCount = groups.size();
        for (int i = 0; i < gCount; i++) {
            TextGroup g1 = groups.get(i);
            int len1 = g1.text.length();
            for (int j = i + 1; j < gCount; j++) {
                TextGroup g2 = groups.get(j);
                if (g2.text.length() - len1 >= COPY_LIMIT) break;
                if (!histogramClose(g1.freq, g2.freq)) continue;
                if (boundedLevenshtein(g1.text, g2.text, COPY_LIMIT - 1) < COPY_LIMIT) {
                    for (String p1 : g1.paths) {
                        copies.computeIfAbsent(p1, k -> new TreeSet<>()).addAll(g2.paths);
                    }
                    for (String p2 : g2.paths) {
                        copies.computeIfAbsent(p2, k -> new TreeSet<>()).addAll(g1.paths);
                    }
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, TreeSet<String>> entry : copies.entrySet()) {
            out.append(entry.getKey()).append('\n');
            for (String dup : entry.getValue()) {
                out.append(dup).append('\n');
            }
        }
        System.out.print(out);
    }
}
