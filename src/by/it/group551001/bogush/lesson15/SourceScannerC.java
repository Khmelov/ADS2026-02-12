package by.it.group551001.bogush.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int COPY_THRESHOLD = 10;

    private static class SourceFile {
        final String relativePath;
        final char[] chars;
        final int length;
        final char[] uniqueChars;
        final int[] uniqueCounts;

        SourceFile(String relativePath, String normalizedText) {
            this.relativePath = relativePath;
            this.chars = normalizedText.toCharArray();
            this.length = this.chars.length;

            int[] counts = new int[65536];
            int distinct = 0;
            for (char c : this.chars) {
                if (counts[c] == 0) {
                    distinct++;
                }
                counts[c]++;
            }

            this.uniqueChars = new char[distinct];
            this.uniqueCounts = new int[distinct];
            int idx = 0;
            for (int c = 0; c < counts.length; c++) {
                if (counts[c] > 0) {
                    this.uniqueChars[idx] = (char) c;
                    this.uniqueCounts[idx] = counts[c];
                    idx++;
                }
            }
        }
    }

    private static final class EditDistanceWorkspace {
        int[] prev = new int[4096];
        int[] curr = new int[4096];
        int[] countsB = new int[65536];

        void ensureCapacity(int size) {
            if (prev.length < size) {
                int newCap = Math.max(size, prev.length * 2);
                prev = new int[newCap];
                curr = new int[newCap];
            }
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<SourceFile> files = new ArrayList<>();

        if (Files.exists(root)) {
            try (Stream<Path> walk = Files.walk(root)) {
                walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                        .forEach(p -> {
                            String content = readIgnoringErrors(p);
                            if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String noComments = removeComments(content);
                            String noPkgImports = stripPackageAndImports(noComments);
                            String normalized = collapseWhitespace(noPkgImports);

                            String relPath = root.relativize(p).toString();
                            files.add(new SourceFile(relPath, normalized));
                        });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        files.sort(Comparator.comparingInt(f -> f.length));

        Map<String, TreeSet<String>> copiesMap = new TreeMap<>();
        EditDistanceWorkspace ws = new EditDistanceWorkspace();

        int count = files.size();
        for (int i = 0; i < count; i++) {
            SourceFile f1 = files.get(i);
            int len1 = f1.length;

            for (int j = i + 1; j < count; j++) {
                SourceFile f2 = files.get(j);
                int len2 = f2.length;

                if (len2 - len1 >= COPY_THRESHOLD) {
                    break;
                }

                if (!canBeWithinDistance(f1, f2, COPY_THRESHOLD, ws.countsB)) {
                    continue;
                }

                if (levenshteinBounded(f1.chars, f2.chars, COPY_THRESHOLD, ws) < COPY_THRESHOLD) {
                    copiesMap.computeIfAbsent(f1.relativePath, k -> new TreeSet<>()).add(f2.relativePath);
                    copiesMap.computeIfAbsent(f2.relativePath, k -> new TreeSet<>()).add(f1.relativePath);
                }
            }
        }

        for (Map.Entry<String, TreeSet<String>> entry : copiesMap.entrySet()) {
            System.out.println(entry.getKey());
            for (String copyPath : entry.getValue()) {
                System.out.println(copyPath);
            }
        }
    }

    private static boolean canBeWithinDistance(SourceFile a, SourceFile b, int maxDist, int[] countsB) {
        for (int i = 0; i < b.uniqueChars.length; i++) {
            countsB[b.uniqueChars[i]] = b.uniqueCounts[i];
        }

        int deficit = 0;
        boolean possible = true;
        for (int i = 0; i < a.uniqueChars.length; i++) {
            char c = a.uniqueChars[i];
            int diff = a.uniqueCounts[i] - countsB[c];
            if (diff > 0) {
                deficit += diff;
                if (deficit >= maxDist) {
                    possible = false;
                    break;
                }
            }
        }

        for (int i = 0; i < b.uniqueChars.length; i++) {
            countsB[b.uniqueChars[i]] = 0;
        }

        return possible;
    }

    private static int levenshteinBounded(char[] a, char[] b, int maxDist, EditDistanceWorkspace ws) {
        int n = a.length;
        int m = b.length;

        if (Math.abs(n - m) >= maxDist) {
            return maxDist;
        }
        if (n == 0) {
            return Math.min(m, maxDist);
        }
        if (m == 0) {
            return Math.min(n, maxDist);
        }

        if (n > m) {
            char[] tmpArr = a;
            a = b;
            b = tmpArr;
            int tmpLen = n;
            n = m;
            m = tmpLen;
        }

        ws.ensureCapacity(m + 2);
        int[] prev = ws.prev;
        int[] curr = ws.curr;

        final int inf = maxDist + 1;
        int initLimit = Math.min(m, maxDist);
        for (int j = 0; j <= initLimit; j++) {
            prev[j] = j;
        }
        if (initLimit + 1 <= m) {
            prev[initLimit + 1] = inf;
        }

        for (int i = 1; i <= n; i++) {
            char c1 = a[i - 1];

            int from = Math.max(1, i - maxDist);
            int to = Math.min(m, i + maxDist);

            if (i - maxDist <= 0) {
                curr[0] = i;
            } else {
                curr[from - 1] = inf;
            }

            if (to < m) {
                curr[to + 1] = inf;
            }

            for (int j = from; j <= to; j++) {
                int cost = (c1 == b[j - 1]) ? 0 : 1;
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;
                curr[j] = Math.min(Math.min(del, ins), sub);
            }

            ws.prev = curr;
            ws.curr = prev;
            prev = ws.prev;
            curr = ws.curr;
        }

        return Math.min(prev[m], maxDist);
    }

    private static String readIgnoringErrors(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            CharBuffer decoded = decoder.decode(ByteBuffer.wrap(bytes));
            return decoded.toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (c == '"') {
                sb.append(c);
                i++;
                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);
                    if (sc == '\\' && i + 1 < n) {
                        i++;
                        sb.append(text.charAt(i));
                    } else if (sc == '"') {
                        i++;
                        break;
                    }
                    i++;
                }
            } else if (c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char cc = text.charAt(i);
                    sb.append(cc);
                    if (cc == '\\' && i + 1 < n) {
                        i++;
                        sb.append(text.charAt(i));
                    } else if (cc == '\'') {
                        i++;
                        break;
                    }
                    i++;
                }
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i < n) {
                    if (text.charAt(i) == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static String stripPackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        boolean atStatementStart = true;

        while (i < n) {
            char c = text.charAt(i);

            if (c == '"' || c == '\'') {
                char quote = c;
                sb.append(c);
                i++;
                while (i < n) {
                    char qc = text.charAt(i);
                    sb.append(qc);
                    if (qc == '\\' && i + 1 < n) {
                        i++;
                        sb.append(text.charAt(i));
                    } else if (qc == quote) {
                        i++;
                        break;
                    }
                    i++;
                }
                atStatementStart = false;
                continue;
            }

            if (atStatementStart && Character.isWhitespace(c)) {
                sb.append(c);
                i++;
                continue;
            }

            if (atStatementStart && (startsWithKeyword(text, i, n, "package") || startsWithKeyword(text, i, n, "import"))) {
                while (i < n && text.charAt(i) != ';') {
                    i++;
                }
                if (i < n && text.charAt(i) == ';') {
                    i++;
                }
                sb.append('\n');
                atStatementStart = true;
                continue;
            }

            sb.append(c);
            if (c == ';' || c == '{' || c == '}') {
                atStatementStart = true;
            } else if (!Character.isWhitespace(c)) {
                atStatementStart = false;
            }
            i++;
        }
        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int start, int end, String keyword) {
        int kLen = keyword.length();
        if (end - start < kLen) {
            return false;
        }
        if (!text.regionMatches(start, keyword, 0, kLen)) {
            return false;
        }
        return start + kLen == end || !Character.isJavaIdentifierPart(text.charAt(start + kLen));
    }

    private static String collapseWhitespace(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        boolean inSpace = false;

        for (int i = 0; i < n; i++) {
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
        }
        return sb.toString().trim();
    }
}
