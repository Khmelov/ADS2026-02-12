package by.it.group510901.poltorak.lesson15;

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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int MAX_EDITS = 9;

    private static class FileEntry {
        final String relativePath;
        final String text;

        FileEntry(String relativePath, String text) {
            this.relativePath = relativePath;
            this.text = text;
        }
    }

    private static final ThreadLocal<CharsetDecoder> DECODER = ThreadLocal.withInitial(() ->
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
    );

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(srcPath)) {
            javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return;
        }
        List<FileEntry> entries = javaFiles.parallelStream()
                .map(path -> processFile(srcPath, path))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        entries.sort(Comparator.comparingInt((FileEntry e) -> e.text.length())
                .thenComparing(e -> e.relativePath));

        int n = entries.size();
        @SuppressWarnings("unchecked")
        List<String>[] copies = new List[n];
        for (int i = 0; i < n; i++) {
            copies[i] = Collections.synchronizedList(new ArrayList<>());
        }
        IntStream.range(0, n).parallel().forEach(i -> {
            FileEntry entryI = entries.get(i);
            String textI = entryI.text;
            int lenI = textI.length();

            for (int j = i + 1; j < n; j++) {
                FileEntry entryJ = entries.get(j);
                String textJ = entryJ.text;
                int lenJ = textJ.length();
                if (lenJ - lenI > MAX_EDITS) {
                    break;
                }

                if (isCopy(textI, textJ, MAX_EDITS)) {
                    copies[i].add(entryJ.relativePath);
                    copies[j].add(entryI.relativePath);
                }
            }
        });
        List<Integer> filesWithCopies = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (!copies[i].isEmpty()) {
                filesWithCopies.add(i);
            }
        }
        filesWithCopies.sort(Comparator.comparing(idx -> entries.get(idx).relativePath));

        StringBuilder out = new StringBuilder();
        for (int idx : filesWithCopies) {
            out.append(entries.get(idx).relativePath).append('\n');
            List<String> fileCopies = copies[idx];
            Collections.sort(fileCopies);
            for (String copyPath : fileCopies) {
                out.append(copyPath).append('\n');
            }
        }
        System.out.print(out);
    }

    private static FileEntry processFile(Path srcPath, Path path) {
        String content = readFileIgnoreMalformed(path);
        if (content == null) {
            return null;
        }
        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return null;
        }
        String withoutPkgImportsAndComments = stripPackageImportsAndComments(content);
        String normalized = normalizeWhitespace(withoutPkgImportsAndComments);

        String relPath = srcPath.relativize(path).toString();
        return new FileEntry(relPath, normalized);
    }

    private static String readFileIgnoreMalformed(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = DECODER.get();
            decoder.reset();
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }
    private static String stripPackageImportsAndComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);

        int i = 0;
        boolean atStatementStart = true;

        while (i < n) {
            char c = text.charAt(i);

            if (atStatementStart && (c == ' ' || c == '\t' || c == '\r')) {
                sb.append(c);
                i++;
                continue;
            }
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
                continue;
            }
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i < n) {
                    if (text.charAt(i) == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
                continue;
            }
            if (atStatementStart && (isKeywordAt(text, i, "package") || isKeywordAt(text, i, "import"))) {
                while (i < n && text.charAt(i) != ';') {
                    i++;
                }
                if (i < n && text.charAt(i) == ';') {
                    i++;
                }
                while (i < n && (text.charAt(i) == ' ' || text.charAt(i) == '\t' || text.charAt(i) == '\r')) {
                    i++;
                }
                if (i < n && text.charAt(i) == '\n') {
                    i++;
                }
                atStatementStart = true;
                continue;
            }
            if (c == '"') {
                atStatementStart = false;
                sb.append(c);
                i++;
                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);
                    i++;
                    if (sc == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (sc == '"') {
                        break;
                    }
                }
                continue;
            }
            if (c == '\'') {
                atStatementStart = false;
                sb.append(c);
                i++;
                while (i < n) {
                    char cc = text.charAt(i);
                    sb.append(cc);
                    i++;
                    if (cc == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (cc == '\'') {
                        break;
                    }
                }
                continue;
            }

            sb.append(c);
            if (c == '\n' || c == ';') {
                atStatementStart = true;
            } else {
                atStatementStart = false;
            }
            i++;
        }

        return sb.toString();
    }

    private static boolean isKeywordAt(String text, int pos, String keyword) {
        int len = keyword.length();
        if (pos + len > text.length() || !text.startsWith(keyword, pos)) {
            return false;
        }
        if (pos + len == text.length()) {
            return true;
        }
        char next = text.charAt(pos + len);
        return next <= ' ' || next == ';';
    }
    private static String normalizeWhitespace(String text) {
        int n = text.length();
        int start = 0;
        while (start < n && text.charAt(start) < 33) {
            start++;
        }
        int end = n - 1;
        while (end >= start && text.charAt(end) < 33) {
            end--;
        }

        if (start > end) {
            return "";
        }

        StringBuilder sb = new StringBuilder(end - start + 1);
        boolean inWhitespace = false;
        for (int i = start; i <= end; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inWhitespace) {
                    sb.append(' ');
                    inWhitespace = true;
                }
            } else {
                sb.append(c);
                inWhitespace = false;
            }
        }
        return sb.toString();
    }

    private static boolean isCopy(String s1, String s2, int maxDist) {
        if (s1.equals(s2)) {
            return true;
        }

        int len1 = s1.length();
        int len2 = s2.length();
        if (Math.abs(len1 - len2) > maxDist) {
            return false;
        }
        int prefix = 0;
        int minLen = Math.min(len1, len2);
        while (prefix < minLen && s1.charAt(prefix) == s2.charAt(prefix)) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < (minLen - prefix)
                && s1.charAt(len1 - 1 - suffix) == s2.charAt(len2 - 1 - suffix)) {
            suffix++;
        }

        int n = len1 - prefix - suffix;
        int m = len2 - prefix - suffix;

        if (n == 0) {
            return m <= maxDist;
        }
        if (m == 0) {
            return n <= maxDist;
        }
        if (n > m) {
            String tmpS = s1;
            s1 = s2;
            s2 = tmpS;
            int tmpL = n;
            n = m;
            m = tmpL;
        }

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            prev[i] = i;
        }

        int inf = maxDist + 1;
        for (int j = 1; j <= m; j++) {
            char c2 = s2.charAt(prefix + j - 1);

            int from = Math.max(1, j - maxDist);
            int to = Math.min(n, j + maxDist);

            if (from > 1) {
                curr[from - 1] = inf;
            }
            curr[0] = j;

            int rowMin = inf;
            for (int i = from; i <= to; i++) {
                int cost = (s1.charAt(prefix + i - 1) == c2) ? 0 : 1;
                int del = prev[i] + 1;
                int ins = curr[i - 1] + 1;
                int sub = prev[i - 1] + cost;

                int val = Math.min(Math.min(del, ins), sub);
                curr[i] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }

            if (to < n) {
                curr[to + 1] = inf;
            }
            if (rowMin > maxDist) {
                return false;
            }

            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        return prev[n] <= maxDist;
    }
}