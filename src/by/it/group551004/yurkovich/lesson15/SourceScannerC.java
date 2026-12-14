package by.it.group551004.yurkovich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerC {
    private static class SourceFile {
        final String path;
        final String normalized;

        SourceFile(String path, String normalized) {
            this.path = path;
            this.normalized = normalized;
        }
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<SourceFile> files = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                .forEach(p -> {
                    String content = readSafe(p);
                    if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                        return;
                    }
                    String noPkgImp = stripPackageAndImports(content);
                    String noComments = removeComments(noPkgImp);
                    String normalized = normalizeWhitespace(noComments);
                    files.add(new SourceFile(root.relativize(p).toString(), normalized));
                });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        files.sort(Comparator.comparingInt(f -> f.normalized.length()));

        int count = files.size();
        Map<String, List<String>> copies = new TreeMap<>();
        for (int i = 0; i < count; i++) {
            SourceFile a = files.get(i);
            int lenA = a.normalized.length();
            for (int j = i + 1; j < count; j++) {
                SourceFile b = files.get(j);
                if (b.normalized.length() - lenA >= 10) {
                    break;
                }
                if (levenshteinLessThan(a.normalized, b.normalized, 10)) {
                    copies.computeIfAbsent(a.path, k -> new ArrayList<>()).add(b.path);
                    copies.computeIfAbsent(b.path, k -> new ArrayList<>()).add(a.path);
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, List<String>> entry : copies.entrySet()) {
            out.append(entry.getKey()).append('\n');
            List<String> list = entry.getValue();
            Collections.sort(list);
            for (String copyPath : list) {
                out.append(copyPath).append('\n');
            }
        }
        System.out.print(out);
    }

    private static String readSafe(Path p) {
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

    private static String stripPackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            }
            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();
            if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                sb.append(line);
                if (lineEnd < n) {
                    sb.append('\n');
                }
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    private static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int state = 0;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';
            switch (state) {
                case 0:
                    if (c == '/' && next == '/') {
                        state = 1;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 2;
                        i++;
                    } else if (c == '"') {
                        sb.append(c);
                        state = 3;
                    } else if (c == '\'') {
                        sb.append(c);
                        state = 4;
                    } else {
                        sb.append(c);
                    }
                    break;
                case 1:
                    if (c == '\n') {
                        sb.append('\n');
                        state = 0;
                    }
                    break;
                case 2:
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    }
                    break;
                case 3:
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(s.charAt(++i));
                    } else if (c == '"') {
                        state = 0;
                    }
                    break;
                case 4:
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(s.charAt(++i));
                    } else if (c == '\'') {
                        state = 0;
                    }
                    break;
            }
        }
        return sb.toString();
    }

    private static String normalizeWhitespace(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean inSpace = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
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
        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == ' ') {
            sb.setLength(len - 1);
        }
        return sb.toString();
    }

    private static boolean levenshteinLessThan(String a, String b, int limit) {
        int n = a.length();
        int m = b.length();
        if (Math.abs(n - m) >= limit) {
            return false;
        }
        if (n > m) {
            String tmp = a;
            a = b;
            b = tmp;
            int t = n;
            n = m;
            m = t;
        }

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            prev[i] = i;
        }

        for (int j = 1; j <= m; j++) {
            char bj = b.charAt(j - 1);
            curr[0] = j;
            int minInRow = curr[0];
            int low = Math.max(1, j - limit + 1);
            int high = Math.min(n, j + limit - 1);

            if (low > 1) {
                curr[low - 1] = limit;
            }
            for (int i = low; i <= high; i++) {
                int cost = (a.charAt(i - 1) == bj) ? 0 : 1;
                int val = Math.min(
                        Math.min(curr[i - 1] + 1, prev[i] + 1),
                        prev[i - 1] + cost
                );
                curr[i] = val;
                if (val < minInRow) {
                    minInRow = val;
                }
            }
            if (high < n) {
                curr[high + 1] = limit;
            }
            if (minInRow >= limit) {
                return false;
            }
            int[] swap = prev;
            prev = curr;
            curr = swap;
        }
        return prev[n] < limit;
    }
}
