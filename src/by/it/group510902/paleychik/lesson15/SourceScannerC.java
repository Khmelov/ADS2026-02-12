package by.it.group510902.paleychik.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {

    private static final int COPY_THRESHOLD = 10;

    private static class FileEntry {
        final String path;
        final String content;
        final long charMask; // 64-битная сигнатура символов для фильтрации за O(1)
        final List<String> copies = new ArrayList<>();

        FileEntry(String path, String content) {
            this.path = path;
            this.content = content;
            long mask = 0L;
            for (int i = 0, n = content.length(); i < n; i++) {
                mask |= 1L << (content.charAt(i) & 63);
            }
            this.charMask = mask;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        List<FileEntry> files = new ArrayList<>();

        try {
            Files.walkFileTree(srcPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path p, BasicFileAttributes attrs) {
                    if (p.toString().endsWith(".java")) {
                        try {
                            String raw = Files.readString(p);
                            if (raw.contains("@Test") || raw.contains("org.junit.Test")) {
                                return FileVisitResult.CONTINUE;
                            }

                            String processed = processContent(raw);
                            String relPath = srcPath.relativize(p).toString();
                            files.add(new FileEntry(relPath, processed));
                        } catch (MalformedInputException ignored) {
                        } catch (IOException ignored) {
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Сортируем по длине для мгновенного отсечения через break
        files.sort(Comparator.comparingInt(f -> f.content.length()));

        // Переиспользуем буферы для полосатого Левенштейна без лишних аллокаций памяти
        int maxLen = files.isEmpty() ? 0 : files.get(files.size() - 1).content.length();
        int[] prev = new int[maxLen + 1];
        int[] curr = new int[maxLen + 1];

        int n = files.size();
        for (int i = 0; i < n; i++) {
            FileEntry f1 = files.get(i);
            String s1 = f1.content;
            int len1 = s1.length();
            long mask1 = f1.charMask;

            for (int j = i + 1; j < n; j++) {
                FileEntry f2 = files.get(j);
                String s2 = f2.content;
                int len2 = s2.length();

                if (len2 - len1 >= COPY_THRESHOLD) {
                    break;
                }

                // Фильтр за 1 такт CPU: если различается >= 10 корзин символов, расстояние >= 10
                if (Long.bitCount(mask1 ^ f2.charMask) >= COPY_THRESHOLD) {
                    continue;
                }

                if (isCopy(s1, s2, COPY_THRESHOLD, prev, curr)) {
                    f1.copies.add(f2.path);
                    f2.copies.add(f1.path);
                }
            }
        }

        files.sort(Comparator.comparing(f -> f.path));

        StringBuilder out = new StringBuilder();
        for (FileEntry entry : files) {
            if (!entry.copies.isEmpty()) {
                entry.copies.sort(String::compareTo);
                out.append(entry.path).append('\n');
                for (String copyPath : entry.copies) {
                    out.append(copyPath).append('\n');
                }
            }
        }
        System.out.print(out);
    }

    private static String processContent(String text) {
        String noComments = removeComments(text);

        int len = noComments.length();
        StringBuilder withoutHeaders = new StringBuilder(len);
        int i = 0;
        while (i < len) {
            int lineStart = i;
            while (i < len && noComments.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < len && noComments.charAt(i) == '\n') {
                i++;
            }

            int trimmedStart = lineStart;
            while (trimmedStart < lineEnd && noComments.charAt(trimmedStart) <= ' ') {
                trimmedStart++;
            }

            boolean isPackage = noComments.startsWith("package ", trimmedStart)
                    || noComments.startsWith("package\t", trimmedStart);
            boolean isImport = noComments.startsWith("import ", trimmedStart)
                    || noComments.startsWith("import\t", trimmedStart);

            if (!isPackage && !isImport) {
                withoutHeaders.append(noComments, lineStart, i);
            }
        }

        int hLen = withoutHeaders.length();
        StringBuilder normalized = new StringBuilder(hLen);
        boolean inWhitespace = false;

        for (int k = 0; k < hLen; k++) {
            char c = withoutHeaders.charAt(k);
            if (c < 33) {
                if (!inWhitespace) {
                    normalized.append(' ');
                    inWhitespace = true;
                }
            } else {
                normalized.append(c);
                inWhitespace = false;
            }
        }

        return normalized.toString().trim();
    }

    private static String removeComments(String text) {
        int len = text.length();
        StringBuilder out = new StringBuilder(len);

        final int NORMAL = 0;
        final int LINE_COMMENT = 1;
        final int BLOCK_COMMENT = 2;
        final int STRING_LITERAL = 3;
        final int CHAR_LITERAL = 4;

        int state = NORMAL;
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case NORMAL:
                    if (c == '/' && next == '/') {
                        state = LINE_COMMENT;
                        i += 2;
                    } else if (c == '/' && next == '*') {
                        state = BLOCK_COMMENT;
                        i += 2;
                    } else if (c == '"') {
                        state = STRING_LITERAL;
                        out.append(c);
                        i++;
                    } else if (c == '\'') {
                        state = CHAR_LITERAL;
                        out.append(c);
                        i++;
                    } else {
                        out.append(c);
                        i++;
                    }
                    break;

                case LINE_COMMENT:
                    if (c == '\n') {
                        state = NORMAL;
                        out.append(c);
                    }
                    i++;
                    break;

                case BLOCK_COMMENT:
                    if (c == '*' && next == '/') {
                        state = NORMAL;
                        i += 2;
                    } else {
                        i++;
                    }
                    break;

                case STRING_LITERAL:
                    out.append(c);
                    if (c == '\\' && i + 1 < len) {
                        out.append(next);
                        i += 2;
                    } else if (c == '"') {
                        state = NORMAL;
                        i++;
                    } else {
                        i++;
                    }
                    break;

                case CHAR_LITERAL:
                    out.append(c);
                    if (c == '\\' && i + 1 < len) {
                        out.append(next);
                        i += 2;
                    } else if (c == '\'') {
                        state = NORMAL;
                        i++;
                    } else {
                        i++;
                    }
                    break;
            }
        }
        return out.toString();
    }

    private static boolean isCopy(String s1, String s2, int threshold, int[] prev, int[] curr) {
        if (s1.equals(s2)) {
            return true;
        }

        int n = s1.length();
        int m = s2.length();

        int prefix = 0;
        int minLen = Math.min(n, m);
        while (prefix < minLen && s1.charAt(prefix) == s2.charAt(prefix)) {
            prefix++;
        }

        int suffix = 0;
        while (suffix < (minLen - prefix)
                && s1.charAt(n - 1 - suffix) == s2.charAt(m - 1 - suffix)) {
            suffix++;
        }

        int start1 = prefix;
        int end1 = n - suffix;
        int start2 = prefix;
        int end2 = m - suffix;

        n = end1 - start1;
        m = end2 - start2;

        if (n == 0) return m < threshold;
        if (m == 0) return n < threshold;

        if (n > m) {
            String tmpS = s1; s1 = s2; s2 = tmpS;
            int tmpStart = start1; start1 = start2; start2 = tmpStart;
            int tmpLen = n; n = m; m = tmpLen;
        }

        int maxDiff = threshold - 1;
        for (int i = 0; i <= n; i++) {
            prev[i] = i;
        }

        for (int j = 1; j <= m; j++) {
            char c2 = s2.charAt(start2 + j - 1);

            int from = Math.max(1, j - maxDiff);
            int to = Math.min(n, j + maxDiff);

            Arrays.fill(curr, 0, n + 1, threshold);
            if (from == 1) {
                curr[0] = j;
            }

            int minInRow = threshold;

            for (int i = from; i <= to; i++) {
                int cost = (s1.charAt(start1 + i - 1) == c2) ? 0 : 1;
                int val = Math.min(Math.min(prev[i] + 1, curr[i - 1] + 1), prev[i - 1] + cost);
                curr[i] = val;
                if (val < minInRow) {
                    minInRow = val;
                }
            }

            if (minInRow >= threshold) {
                return false;
            }

            int[] swap = prev;
            prev = curr;
            curr = swap;
        }

        return prev[n] < threshold;
    }
}