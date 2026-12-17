package by.it.group510901.halavachou.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

public class SourceScannerC {

    static class TextGroup {
        String text;
        List<String> paths;
        int[] freq;

        TextGroup(String text, List<String> paths) {
            this.text = text;
            this.paths = paths;
            this.freq = new int[128];
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < 128) {
                    freq[c]++;
                }
            }
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        Map<String, List<String>> textToPaths = new HashMap<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.forEach(p -> {
                if (Files.isRegularFile(p) && p.toString().endsWith(".java")) {
                    String text = readFile(p);
                    if (text == null) {
                        return;
                    }
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        return;
                    }
                    String cleaned = cleanText(text);
                    String relPath = root.relativize(p).toString();
                    textToPaths.computeIfAbsent(cleaned, k -> new ArrayList<>()).add(relPath);
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        List<TextGroup> groups = new ArrayList<>(textToPaths.size());
        for (Map.Entry<String, List<String>> entry : textToPaths.entrySet()) {
            groups.add(new TextGroup(entry.getKey(), entry.getValue()));
        }

        groups.sort(Comparator.comparingInt(g -> g.text.length()));

        Map<String, List<String>> copies = new TreeMap<>();

        for (TextGroup g : groups) {
            if (g.paths.size() > 1) {
                for (String p1 : g.paths) {
                    List<String> list = copies.computeIfAbsent(p1, k -> new ArrayList<>());
                    for (String p2 : g.paths) {
                        if (!p1.equals(p2)) {
                            list.add(p2);
                        }
                    }
                }
            }
        }

        for (int i = 0; i < groups.size(); i++) {
            TextGroup g1 = groups.get(i);
            for (int j = i + 1; j < groups.size(); j++) {
                TextGroup g2 = groups.get(j);
                if (g2.text.length() - g1.text.length() >= 10) {
                    break;
                }
                if (freqDiff(g1.freq, g2.freq) >= 20) {
                    continue;
                }
                if (levenshteinLimited(g1.text, g2.text, 9) < 10) {
                    for (String p1 : g1.paths) {
                        copies.computeIfAbsent(p1, k -> new ArrayList<>()).addAll(g2.paths);
                    }
                    for (String p2 : g2.paths) {
                        copies.computeIfAbsent(p2, k -> new ArrayList<>()).addAll(g1.paths);
                    }
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : copies.entrySet()) {
            out.append(entry.getKey()).append("\n");
            Collections.sort(entry.getValue());
            for (String copyPath : entry.getValue()) {
                out.append(copyPath).append("\n");
            }
        }
        System.out.print(out);
    }

    private static int freqDiff(int[] f1, int[] f2) {
        int diff = 0;
        for (int i = 0; i < 128; i++) {
            diff += Math.abs(f1[i] - f2[i]);
            if (diff >= 20) {
                return diff;
            }
        }
        return diff;
    }

    private static int levenshteinLimited(String s1, String s2, int maxDist) {
        int n = s1.length();
        int m = s2.length();
        if (Math.abs(n - m) > maxDist) {
            return maxDist + 1;
        }

        int inf = maxDist + 1;
        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int j = 0; j <= m; j++) {
            prev[j] = (j <= maxDist) ? j : inf;
        }

        for (int i = 1; i <= n; i++) {
            curr[0] = (i <= maxDist) ? i : inf;
            int from = Math.max(1, i - maxDist);
            int to = Math.min(m, i + maxDist);

            if (from > 1) {
                curr[from - 1] = inf;
            }
            if (to < m) {
                curr[to + 1] = inf;
            }

            int minInRow = (from == 1) ? curr[0] : inf;
            char c1 = s1.charAt(i - 1);

            for (int j = from; j <= to; j++) {
                int cost = (c1 == s2.charAt(j - 1)) ? 0 : 1;
                int val = Math.min(Math.min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost);
                curr[j] = val;
                if (val < minInRow) {
                    minInRow = val;
                }
            }

            if (minInRow > maxDist) {
                return inf;
            }

            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        return prev[m];
    }

    private static String readFile(Path p) {
        try {
            byte[] bytes = Files.readAllBytes(p);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String cleanText(String text) {
        String noComments = removeComments(text);
        StringBuilder sb = new StringBuilder(noComments.length());
        int n = noComments.length();
        int i = 0;

        while (i < n) {
            int lineStart = i;
            while (i < n && noComments.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < n && noComments.charAt(i) == '\n') {
                i++;
            }

            int j = lineStart;
            while (j < lineEnd && noComments.charAt(j) < 33) {
                j++;
            }

            boolean isPackage = noComments.startsWith("package ", j) || noComments.startsWith("package\t", j);
            boolean isImport = noComments.startsWith("import ", j) || noComments.startsWith("import\t", j);

            if (!isPackage && !isImport) {
                sb.append(noComments, lineStart, i);
            }
        }

        StringBuilder res = new StringBuilder(sb.length());
        boolean lastWasSpace = false;
        for (int k = 0; k < sb.length(); k++) {
            char c = sb.charAt(k);
            if (c < 33) {
                if (!lastWasSpace) {
                    res.append(' ');
                    lastWasSpace = true;
                }
            } else {
                res.append(c);
                lastWasSpace = false;
            }
        }

        return res.toString().trim();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    sb.append(c);
                }
            } else if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
            } else {
                if (c == '/' && next == '/') {
                    inLineComment = true;
                    i++;
                } else if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i++;
                } else {
                    sb.append(c);
                    if (c == '"') {
                        inString = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                }
            }
        }
        return sb.toString();
    }
}
