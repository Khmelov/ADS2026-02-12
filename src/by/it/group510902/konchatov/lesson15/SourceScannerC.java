package by.it.group510902.konchatov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SourceScannerC {

    private static final int MAX_EDITS = 10;

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileInfo> files = new ArrayList<>();

        try (var stream = Files.walk(root)) {
            stream.filter(p -> p.toString().endsWith(".java"))
                  .forEach(p -> {
                      try {
                          String text = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                          if (text.contains("@Test") || text.contains("org.junit.Test")) return;

                          String processed = removePackageAndImports(text);
                          processed = removeComments(processed);
                          processed = normalizeSpaces(processed).trim();

                          String relPath = root.relativize(p).toString();
                          files.add(new FileInfo(relPath, processed, buildHistogram(processed)));
                      } catch (IOException ignored) {}
                  });
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        files.sort(Comparator.comparing(f -> f.path));
        int n = files.size();

        int[] parent = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;

        Map<Integer, List<Integer>> byLen = new HashMap<>();
        for (int i = 0; i < n; i++) {
            byLen.computeIfAbsent(files.get(i).text.length(), k -> new ArrayList<>()).add(i);
        }

        for (int i = 0; i < n; i++) {
            FileInfo fi = files.get(i);
            int lenI = fi.text.length();

            for (int delta = -MAX_EDITS + 1; delta <= MAX_EDITS - 1; delta++) {
                List<Integer> candidates = byLen.get(lenI + delta);
                if (candidates == null) continue;

                for (int j : candidates) {
                    if (j <= i || find(parent, i) == find(parent, j)) continue;
                    FileInfo fj = files.get(j);

                    if (histogramDistance(fi.hist, fj.hist) >= MAX_EDITS) continue;
                    if (boundedLevenshtein(fi.text, fj.text, MAX_EDITS) < MAX_EDITS) {
                        union(parent, i, j);
                    }
                }
            }
        }


        Map<Integer, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < n; i++) {
            groups.computeIfAbsent(find(parent, i), k -> new ArrayList<>()).add(i);
        }

        StringBuilder result = new StringBuilder();
        List<List<Integer>> resultGroups = new ArrayList<>();
        for (List<Integer> group : groups.values()) {
            if (group.size() > 1) {
                group.sort(Comparator.comparing(idx -> files.get(idx).path));
                resultGroups.add(group);
            }
        }
        resultGroups.sort(Comparator.comparing(g -> files.get(g.get(0)).path));

        for (List<Integer> group : resultGroups) {
            for (int idx : group) {
                result.append(files.get(idx).path).append('\n');
            }
        }

        System.out.print(result);
    }

    private static int[] buildHistogram(String s) {
        int[] h = new int[65536];
        for (int i = 0; i < s.length(); i++) h[s.charAt(i)]++;
        return h;
    }

    private static int histogramDistance(int[] a, int[] b) {
        int diff = 0;
        for (int i = 0; i < a.length; i++) {
            diff += Math.abs(a[i] - b[i]);
            if (diff >= MAX_EDITS * 2) return diff;
        }
        return diff;
    }

    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int[] parent, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
        if (ra != rb) parent[rb] = ra;
    }

    private static int boundedLevenshtein(String a, String b, int maxDist) {
        int la = a.length(), lb = b.length();
        if (Math.abs(la - lb) >= maxDist) return maxDist;

        int prefix = 0, minLen = Math.min(la, lb);
        while (prefix < minLen && a.charAt(prefix) == b.charAt(prefix)) prefix++;

        int suffix = 0;
        while (suffix < minLen - prefix && a.charAt(la - 1 - suffix) == b.charAt(lb - 1 - suffix)) suffix++;

        int aStart = prefix, aEnd = Math.max(aStart, la - suffix);
        int bStart = prefix, bEnd = Math.max(bStart, lb - suffix);

        int aLen = aEnd - aStart, bLen = bEnd - bStart;
        if (aLen == 0) return Math.min(bLen, maxDist);
        if (bLen == 0) return Math.min(aLen, maxDist);
        if (Math.abs(aLen - bLen) >= maxDist) return maxDist;

        int[] prev = new int[bLen + 1];
        int[] curr = new int[bLen + 1];
        for (int j = 0; j <= bLen; j++) prev[j] = j;

        for (int i = 1; i <= aLen; i++) {
            curr[0] = i;
            int rowMin = i;
            char ca = a.charAt(aStart + i - 1);

            for (int j = 1; j <= bLen; j++) {
                int cost = (ca == b.charAt(bStart + j - 1)) ? 0 : 1;
                curr[j] = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost);
                if (curr[j] < rowMin) rowMin = curr[j];
            }
            if (rowMin >= maxDist) return maxDist;
            
            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[bLen];
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();
            if (!trimmed.startsWith("package") && !trimmed.startsWith("import")) {
                sb.append(line).append('\n');
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length(), i = 0;

        while (i < n) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);
                if (next == '/') {
                    int end = text.indexOf('\n', i);
                    i = (end == -1) ? n : end;
                    continue;
                }
                if (next == '*') {
                    int end = text.indexOf("*/", i + 2);
                    i = (end == -1) ? n : end + 2;
                    continue;
                }
            }

            if (c == '"' || c == '\'') {
                char quote = c;
                sb.append(c);
                i++;
                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    i++;
                    if (sc == quote) break;
                }
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private static String normalizeSpaces(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length(), i = 0;
        boolean inSpace = false;
        while (i < n) {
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
            i++;
        }
        return sb.toString();
    }

    private static class FileInfo {
        final String path;
        final String text;
        final int[] hist;

        FileInfo(String path, String text, int[] hist) {
            this.path = path;
            this.text = text;
            this.hist = hist;
        }
    }
}