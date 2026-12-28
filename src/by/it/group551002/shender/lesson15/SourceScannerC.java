package by.it.group551002.shender.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerC {

    private static class FileEntry {
        final String relPath;
        final String normalized;

        FileEntry(String relPath, String normalized) {
            this.relPath = relPath;
            this.normalized = normalized;
        }
    }

    private static class UniqueGroup {
        final String text;
        final int[] freq;
        final List<String> paths;

        UniqueGroup(String text, List<String> paths) {
            this.text = text;
            this.paths = paths;
            this.freq = new int[128];
            for (int i = 0; i < text.length(); i++) {
                this.freq[text.charAt(i) & 127]++;
            }
        }
    }

    private static final ThreadLocal<CharsetDecoder> DECODER = ThreadLocal.withInitial(() ->
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
    );

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(srcPath)) {
            javaFiles = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<FileEntry> entries = javaFiles.parallelStream()
                .map(path -> {
                    try {
                        String content = readFileIgnoringErrors(path);
                        if (content.contains("@Test") || content.contains("org.junit.Test")) {
                            return null;
                        }
                        String cleaned = removeComments(content);
                        cleaned = removePackageAndImports(cleaned);
                        cleaned = collapseWhitespace(cleaned);
                        String relPath = srcPath.relativize(path).toString();
                        return new FileEntry(relPath, cleaned);
                    } catch (IOException e) {
                        return null;
                    }
                })
                .filter(e -> e != null)
                .collect(Collectors.toList());

        // Группируем полностью идентичные после очистки файлы, чтобы не считать для них Левенштейна
        Map<String, List<String>> identicalMap = new HashMap<>(entries.size());
        for (FileEntry entry : entries) {
            identicalMap.computeIfAbsent(entry.normalized, k -> new ArrayList<>()).add(entry.relPath);
        }

        List<UniqueGroup> groups = new ArrayList<>(identicalMap.size());
        for (Map.Entry<String, List<String>> e : identicalMap.entrySet()) {
            groups.add(new UniqueGroup(e.getKey(), e.getValue()));
        }
        groups.sort(Comparator.comparingInt(g -> g.text.length()));

        Map<String, TreeSet<String>> copiesMap = new TreeMap<>();

        // 1. Все файлы внутри одной группы имеют расстояние 0 (< 10)
        for (UniqueGroup g : groups) {
            if (g.paths.size() > 1) {
                for (String p1 : g.paths) {
                    TreeSet<String> set = copiesMap.computeIfAbsent(p1, k -> new TreeSet<>());
                    for (String p2 : g.paths) {
                        if (!p1.equals(p2)) {
                            set.add(p2);
                        }
                    }
                }
            }
        }

        // 2. Сравниваем только уникальные тексты близкой длины
        int totalGroups = groups.size();
        for (int i = 0; i < totalGroups; i++) {
            UniqueGroup g1 = groups.get(i);
            int len1 = g1.text.length();

            for (int j = i + 1; j < totalGroups; j++) {
                UniqueGroup g2 = groups.get(j);
                if (g2.text.length() - len1 >= 10) {
                    break;
                }

                if (!passFrequencyFilter(g1.freq, g2.freq, 9)) {
                    continue;
                }

                if (levenshteinWithinLimit(g1.text, g2.text, 9) < 10) {
                    for (String p1 : g1.paths) {
                        copiesMap.computeIfAbsent(p1, k -> new TreeSet<>()).addAll(g2.paths);
                    }
                    for (String p2 : g2.paths) {
                        copiesMap.computeIfAbsent(p2, k -> new TreeSet<>()).addAll(g1.paths);
                    }
                }
            }
        }

        // Выводим весь результат за один вызов System.out.print
        StringBuilder out = new StringBuilder(copiesMap.size() * 64);
        for (Map.Entry<String, TreeSet<String>> entry : copiesMap.entrySet()) {
            out.append(entry.getKey()).append('\n');
            for (String copyPath : entry.getValue()) {
                out.append(copyPath).append('\n');
            }
        }
        System.out.print(out);
    }

    private static boolean passFrequencyFilter(int[] f1, int[] f2, int limit) {
        int diff = 0;
        int maxDiff = limit * 2;
        for (int i = 0; i < 128; i++) {
            diff += Math.abs(f1[i] - f2[i]);
            if (diff > maxDiff) return false;
        }
        return true;
    }

    private static String readFileIgnoringErrors(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = DECODER.get();
        decoder.reset();
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int state = 0;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            if (state == 0) {
                if (c == '/' && next == '/') {
                    state = 1;
                    i++;
                } else if (c == '/' && next == '*') {
                    state = 2;
                    i++;
                } else if (c == '"') {
                    state = 3;
                    sb.append(c);
                } else if (c == '\'') {
                    state = 4;
                    sb.append(c);
                } else {
                    sb.append(c);
                }
            } else if (state == 1) {
                if (c == '\n') {
                    state = 0;
                    sb.append(c);
                }
            } else if (state == 2) {
                if (c == '*' && next == '/') {
                    state = 0;
                    i++;
                }
            } else if (state == 3) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '"') {
                    state = 0;
                }
            } else if (state == 4) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '\'') {
                    state = 0;
                }
            }
        }
        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        while (i < n) {
            int lineStart = i;
            while (i < n && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
                i++;
            }

            if (startsWithKeyword(text, i, "package") || startsWithKeyword(text, i, "import")) {
                while (i < n && text.charAt(i) != ';') {
                    i++;
                }
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
                if (i < n && text.charAt(i) == '\n') {
                    i++;
                }
            } else {
                int lineEnd = text.indexOf('\n', lineStart);
                if (lineEnd == -1) {
                    sb.append(text, lineStart, n);
                    break;
                } else {
                    sb.append(text, lineStart, lineEnd + 1);
                    i = lineEnd + 1;
                }
            }
        }
        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int offset, String keyword) {
        int len = keyword.length();
        if (offset + len >= text.length()) return false;
        if (!text.startsWith(keyword, offset)) return false;
        char next = text.charAt(offset + len);
        return next == ' ' || next == '\t' || next == '\r' || next == '\n';
    }

    private static String collapseWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean inSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inSpace && sb.length() > 0) {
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

    private static int levenshteinWithinLimit(String s1, String s2, int limit) {
        int len1 = s1.length();
        int len2 = s2.length();
        if (Math.abs(len1 - len2) > limit) return limit + 1;

        int start = 0;
        while (start < len1 && start < len2 && s1.charAt(start) == s2.charAt(start)) {
            start++;
        }
        int end1 = len1 - 1;
        int end2 = len2 - 1;
        while (end1 >= start && end2 >= start && s1.charAt(end1) == s2.charAt(end2)) {
            end1--;
            end2--;
        }

        int n = end1 - start + 1;
        int m = end2 - start + 1;
        if (Math.abs(n - m) > limit) return limit + 1;
        if (n == 0) return m;
        if (m == 0) return n;

        if (n < m) {
            String tmpS = s1; s1 = s2; s2 = tmpS;
            int tmpN = n; n = m; m = tmpN;
        }

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;

        for (int i = 1; i <= n; i++) {
            char c1 = s1.charAt(start + i - 1);
            int from = Math.max(1, i - limit);
            int to = Math.min(m, i + limit);

            Arrays.fill(curr, limit + 1);
            if (from == 1) curr[0] = i;

            int rowMin = limit + 1;
            for (int j = from; j <= to; j++) {
                char c2 = s2.charAt(start + j - 1);
                int cost = (c1 == c2) ? 0 : 1;
                int val = Math.min(prev[j - 1] + cost, Math.min(prev[j] + 1, curr[j - 1] + 1));
                curr[j] = val;
                if (val < rowMin) rowMin = val;
            }

            if (rowMin > limit) return limit + 1;

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev[m];
    }
}
