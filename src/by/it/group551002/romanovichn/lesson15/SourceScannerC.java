package by.it.group551002.romanovichn.lesson15;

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

    private static final int COPY_THRESHOLD = 10;

    private static class UniqueSource {
        final String text;
        final List<String> paths = new ArrayList<>();
        final int[] freq = new int[128];

        UniqueSource(String text) {
            this.text = text;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < 128) {
                    freq[c]++;
                }
            }
        }
    }

    private static String readFileIgnoringErrors(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // Single-pass O(n) state machine to strip comments
    private static String stripComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int state = 0; // 0: NORMAL, 1: STRING, 2: CHAR, 3: LINE_COMMENT, 4: BLOCK_COMMENT

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case 0:
                    if (c == '"') {
                        sb.append(c);
                        state = 1;
                    } else if (c == '\'') {
                        sb.append(c);
                        state = 2;
                    } else if (c == '/' && next == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 4;
                        i++;
                    } else {
                        sb.append(c);
                    }
                    break;
                case 1:
                    sb.append(c);
                    if (c == '\\' && i + 1 < len) {
                        sb.append(text.charAt(++i));
                    } else if (c == '"') {
                        state = 0;
                    }
                    break;
                case 2:
                    sb.append(c);
                    if (c == '\\' && i + 1 < len) {
                        sb.append(text.charAt(++i));
                    } else if (c == '\'') {
                        state = 0;
                    }
                    break;
                case 3:
                    if (c == '\n') {
                        sb.append('\n');
                        state = 0;
                    }
                    break;
                case 4:
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    } else if (c == '\n') {
                        sb.append('\n');
                    }
                    break;
            }
        }
        return sb.toString();
    }

    // Removes package and import lines in O(n)
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && text.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < len && text.charAt(i) == '\n') {
                i++;
            }

            int firstNonSpace = lineStart;
            while (firstNonSpace < lineEnd && text.charAt(firstNonSpace) <= 32) {
                firstNonSpace++;
            }

            if (!startsWithKeyword(text, firstNonSpace, lineEnd, "package")
                    && !startsWithKeyword(text, firstNonSpace, lineEnd, "import")) {
                sb.append(text, lineStart, i);
            }
        }
        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int start, int end, String keyword) {
        int kwLen = keyword.length();
        if (end - start < kwLen || !text.regionMatches(start, keyword, 0, kwLen)) {
            return false;
        }
        if (end - start == kwLen) {
            return true;
        }
        char next = text.charAt(start + kwLen);
        return next <= 32 || next == ';';
    }

    // Replaces any sequence of chars < 33 with a single space (32) and trims ends in O(n)
    private static String normalizeWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean inSpace = true;

        for (int i = 0; i < text.length(); i++) {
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

        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ' ') {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }

    // Fast lower bound check using ASCII character frequencies
    private static boolean passesFreqFilter(int[] f1, int[] f2, int limit) {
        int pos = 0;
        int neg = 0;
        for (int i = 0; i < 128; i++) {
            int diff = f1[i] - f2[i];
            if (diff > 0) {
                pos += diff;
                if (pos >= limit) return false;
            } else if (diff < 0) {
                neg -= diff;
                if (neg >= limit) return false;
            }
        }
        return true;
    }

    // Zero-allocation banded Levenshtein with prefix/suffix trimming
    private static int levenshteinBelowLimit(String s1, String s2, int limit, int[] prev, int[] curr) {
        int len1 = s1.length();
        int len2 = s2.length();
        int maxEdits = limit - 1;

        if (Math.abs(len1 - len2) > maxEdits) {
            return limit;
        }

        // Trim common prefix
        int start = 0;
        int minLen = Math.min(len1, len2);
        while (start < minLen && s1.charAt(start) == s2.charAt(start)) {
            start++;
        }

        // Trim common suffix
        int end1 = len1;
        int end2 = len2;
        while (end1 > start && end2 > start && s1.charAt(end1 - 1) == s2.charAt(end2 - 1)) {
            end1--;
            end2--;
        }

        int n = end1 - start;
        int m = end2 - start;

        if (n == 0) return m;
        if (m == 0) return n;

        if (n > m) {
            String tmp = s1;
            s1 = s2;
            s2 = tmp;
            int tmpLen = n;
            n = m;
            m = tmpLen;
        }

        final int INF = limit + 1;
        int initLimit = Math.min(m, maxEdits);
        for (int j = 0; j <= initLimit; j++) {
            prev[j] = j;
        }
        if (initLimit + 1 <= m) {
            prev[initLimit + 1] = INF;
        }

        for (int i = 1; i <= n; i++) {
            int startJ = Math.max(1, i - maxEdits);
            int endJ = Math.min(m, i + maxEdits);

            if (startJ == 1) {
                curr[0] = i;
            } else {
                curr[startJ - 1] = INF;
            }
            if (endJ + 1 <= m) {
                prev[endJ + 1] = INF;
            }

            int rowMin = (startJ == 1) ? i : INF;
            char c1 = s1.charAt(start + i - 1);

            for (int j = startJ; j <= endJ; j++) {
                int cost = (c1 == s2.charAt(start + j - 1)) ? 0 : 1;
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;
                int val = Math.min(Math.min(del, ins), sub);

                curr[j] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }

            if (rowMin > maxEdits) {
                return limit;
            }

            int[] swap = prev;
            prev = curr;
            curr = swap;
        }

        return prev[m];
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);
        if (!Files.exists(srcPath)) {
            return;
        }

        Map<String, UniqueSource> uniqueMap = new HashMap<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(file -> {
                        try {
                            String rawContent = readFileIgnoringErrors(file);
                            if (rawContent.contains("@Test") || rawContent.contains("org.junit.Test")) {
                                return;
                            }

                            String cleaned = stripComments(rawContent);
                            cleaned = removePackageAndImports(cleaned);
                            cleaned = normalizeWhitespace(cleaned);

                            String relPath = srcPath.relativize(file).toString();
                            uniqueMap.computeIfAbsent(cleaned, UniqueSource::new).paths.add(relPath);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        List<UniqueSource> uniqueList = new ArrayList<>(uniqueMap.values());
        uniqueList.sort(Comparator.comparingInt(u -> u.text.length()));

        Map<String, TreeSet<String>> copiesMap = new TreeMap<>();

        // 1. Register exact duplicates (edit distance = 0)
        int maxLen = 0;
        for (UniqueSource u : uniqueList) {
            if (u.text.length() > maxLen) {
                maxLen = u.text.length();
            }
            if (u.paths.size() > 1) {
                for (String p1 : u.paths) {
                    TreeSet<String> set = copiesMap.computeIfAbsent(p1, k -> new TreeSet<>());
                    for (String p2 : u.paths) {
                        if (!p1.equals(p2)) {
                            set.add(p2);
                        }
                    }
                }
            }
        }

        // Reusable DP buffers
        int[] prev = new int[maxLen + 2];
        int[] curr = new int[maxLen + 2];

        // 2. Compare distinct normalized texts with length diff < 10
        for (int i = 0; i < uniqueList.size(); i++) {
            UniqueSource u1 = uniqueList.get(i);
            int len1 = u1.text.length();

            for (int j = i + 1; j < uniqueList.size(); j++) {
                UniqueSource u2 = uniqueList.get(j);
                if (u2.text.length() - len1 >= COPY_THRESHOLD) {
                    break;
                }

                if (!passesFreqFilter(u1.freq, u2.freq, COPY_THRESHOLD)) {
                    continue;
                }

                int dist = levenshteinBelowLimit(u1.text, u2.text, COPY_THRESHOLD, prev, curr);
                if (dist < COPY_THRESHOLD) {
                    for (String p1 : u1.paths) {
                        copiesMap.computeIfAbsent(p1, k -> new TreeSet<>()).addAll(u2.paths);
                    }
                    for (String p2 : u2.paths) {
                        copiesMap.computeIfAbsent(p2, k -> new TreeSet<>()).addAll(u1.paths);
                    }
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, TreeSet<String>> entry : copiesMap.entrySet()) {
            out.append(entry.getKey()).append('\n');
            for (String copyPath : entry.getValue()) {
                out.append(copyPath).append('\n');
            }
        }
        System.out.print(out);
    }
}
