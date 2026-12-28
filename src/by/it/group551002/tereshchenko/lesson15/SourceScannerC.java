package by.it.group551002.tereshchenko.lesson15;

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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SourceScannerC {

    private static final int MAX_DISTANCE = 9;

    static class TextGroup {
        String text;
        List<String> paths;

        TextGroup(String text, List<String> paths) {
            this.text = text;
            this.paths = paths;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);
        File rootDir = new File(src);

        Map<String, List<String>> exactGroups = new HashMap<>();
        scanDirectory(rootDir, root, exactGroups);

        List<TextGroup> groups = new ArrayList<>(exactGroups.size());
        for (Map.Entry<String, List<String>> entry : exactGroups.entrySet()) {
            groups.add(new TextGroup(entry.getKey(), entry.getValue()));
        }
        groups.sort((a, b) -> Integer.compare(a.text.length(), b.text.length()));

        Map<String, List<String>> copiesMap = new TreeMap<>();

        for (TextGroup group : groups) {
            if (group.paths.size() > 1) {
                for (String p1 : group.paths) {
                    List<String> list = copiesMap.computeIfAbsent(p1, k -> new ArrayList<>());
                    for (String p2 : group.paths) {
                        if (!p1.equals(p2)) {
                            list.add(p2);
                        }
                    }
                }
            }
        }

        int n = groups.size();
        int maxLen = (n > 0) ? groups.get(n - 1).text.length() : 0;
        int[] prev = new int[maxLen + 2];
        int[] curr = new int[maxLen + 2];

        for (int i = 0; i < n; i++) {
            TextGroup g1 = groups.get(i);
            int len1 = g1.text.length();

            for (int j = i + 1; j < n; j++) {
                TextGroup g2 = groups.get(j);
                if (g2.text.length() - len1 > MAX_DISTANCE) {
                    break;
                }

                if (isCopy(g1.text, g2.text, MAX_DISTANCE, prev, curr)) {
                    addGroupCopies(g1.paths, g2.paths, copiesMap);
                    addGroupCopies(g2.paths, g1.paths, copiesMap);
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : copiesMap.entrySet()) {
            out.append(entry.getKey()).append('\n');
            List<String> copies = entry.getValue();
            Collections.sort(copies);
            for (String copyPath : copies) {
                out.append(copyPath).append('\n');
            }
        }
        System.out.print(out);
    }

    private static void addGroupCopies(List<String> fromPaths, List<String> toPaths,
                                       Map<String, List<String>> copiesMap) {
        for (String p1 : fromPaths) {
            List<String> list = copiesMap.computeIfAbsent(p1, k -> new ArrayList<>());
            list.addAll(toPaths);
        }
    }

    private static void scanDirectory(File dir, Path root, Map<String, List<String>> exactGroups) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(file, root, exactGroups);
            } else if (file.getName().endsWith(".java")) {
                processFile(file.toPath(), root, exactGroups);
            }
        }
    }

    private static void processFile(Path filePath, Path root, Map<String, List<String>> exactGroups) {
        String text;
        try {
            text = readFile(filePath);
        } catch (IOException e) {
            return;
        }

        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return;
        }

        text = removeComments(text);
        text = removePackageAndImports(text);
        text = normalizeSpaces(text);

        String relativePath = root.relativize(filePath).toString();
        exactGroups.computeIfAbsent(text, k -> new ArrayList<>()).add(relativePath);
    }

    private static String readFile(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder result = new StringBuilder(n);
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2;
            } else if (c == '"') {
                result.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    result.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (ch == '"') {
                        break;
                    }
                }
            } else if (c == '\'') {
                result.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    result.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (ch == '\'') {
                        break;
                    }
                }
            } else {
                result.append(c);
                i++;
            }
        }

        return result.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int start = 0;
        int len = text.length();

        while (start < len) {
            int end = text.indexOf('\n', start);
            if (end == -1) {
                end = len;
            } else {
                end++;
            }

            String line = text.substring(start, end);
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && trimmed.charAt(0) == '\uFEFF') {
                trimmed = trimmed.substring(1).trim();
            }

            boolean isPackage = trimmed.startsWith("package ") || trimmed.startsWith("package\t");
            boolean isImport = trimmed.startsWith("import ") || trimmed.startsWith("import\t");

            if (!isPackage && !isImport) {
                result.append(line);
            }

            start = end;
        }

        return result.toString();
    }

    private static String normalizeSpaces(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean wasSpace = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!wasSpace) {
                    result.append(' ');
                    wasSpace = true;
                }
            } else {
                result.append(c);
                wasSpace = false;
            }
        }

        return result.toString().trim();
    }

    private static boolean isCopy(String a, String b, int maxDist, int[] prev, int[] curr) {
        int lenA = a.length();
        int lenB = b.length();
        if (Math.abs(lenA - lenB) > maxDist) {
            return false;
        }

        int prefix = 0;
        int minLen = Math.min(lenA, lenB);
        while (prefix < minLen && a.charAt(prefix) == b.charAt(prefix)) {
            prefix++;
        }

        int endA = lenA;
        int endB = lenB;
        while (endA > prefix && endB > prefix && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }

        int n = endA - prefix;
        int m = endB - prefix;
        if (n == 0) {
            return m <= maxDist;
        }
        if (m == 0) {
            return n <= maxDist;
        }

        int inf = maxDist + 1;
        int initLimit = Math.min(m, maxDist + 1);
        for (int j = 0; j <= initLimit; j++) {
            prev[j] = (j <= maxDist) ? j : inf;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - maxDist);
            int to = Math.min(m, i + maxDist);

            curr[0] = (i <= maxDist) ? i : inf;
            if (from > 1) {
                curr[from - 1] = inf;
            }

            int rowMin = curr[0];
            char ca = a.charAt(prefix + i - 1);

            for (int j = from; j <= to; j++) {
                int cost = (ca == b.charAt(prefix + j - 1)) ? 0 : 1;
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;

                int val = Math.min(sub, Math.min(del, ins));
                curr[j] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }

            if (to < m) {
                curr[to + 1] = inf;
            }

            if (rowMin > maxDist) {
                return false;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[m] <= maxDist;
    }
}
