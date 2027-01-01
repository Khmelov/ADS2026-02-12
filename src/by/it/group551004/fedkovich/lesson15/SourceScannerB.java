package by.it.group551004.fedkovich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {
    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Object[]> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java")).forEach(p -> {
                try {
                    byte[] bytes = Files.readAllBytes(p);
                    String content = new String(bytes, StandardCharsets.UTF_8);
                    if (content.contains("@Test") || content.contains("org.junit.Test"))
                        return;

                    String processed = removePackageAndImports(content);
                    processed = removeComments(processed);
                    processed = processed.trim();
                    processed = removeEmptyLines(processed);

                    int size = processed.getBytes(StandardCharsets.UTF_8).length;
                    String relPath = root.relativize(p).toString();
                    results.add(new Object[] { size, relPath });
                } catch (IOException e) {
                    // skip
                }
            });
        }

        results.sort((a, b) -> {
            int sa = (int) a[0], sb = (int) b[0];
            if (sa != sb)
                return Integer.compare(sa, sb);
            return ((String) a[1]).compareTo((String) b[1]);
        });

        for (Object[] r : results) {
            System.out.println(r[0] + " " + r[1]);
        }
    }

    static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder();
        int n = text.length();
        int i = 0;
        boolean firstLine = true;
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1)
                lineEnd = n;
            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();
            boolean skip = trimmed.startsWith("package ") || trimmed.startsWith("import ");
            if (!skip) {
                if (!firstLine)
                    sb.append('\n');
                sb.append(line);
                firstLine = false;
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);

            if (c == '"' && i + 2 < n && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                sb.append("\"\"\"");
                i += 3;
                while (i + 2 < n) {
                    char d = s.charAt(i);
                    if (d == '\\' && i + 1 < n) {
                        sb.append(d);
                        sb.append(s.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    if (d == '"' && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                        sb.append("\"\"\"");
                        i += 3;
                        break;
                    }
                    sb.append(d);
                    i++;
                }
                continue;
            }

            if (c == '"') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    if (d == '\\' && i + 1 < n) {
                        sb.append(d);
                        sb.append(s.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    sb.append(d);
                    i++;
                    if (d == '"')
                        break;
                }
                continue;
            }

            if (c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    if (d == '\\' && i + 1 < n) {
                        sb.append(d);
                        sb.append(s.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    sb.append(d);
                    i++;
                    if (d == '\'')
                        break;
                }
                continue;
            }

            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n')
                    i++;
                continue;
            }

            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/'))
                    i++;
                i += 2;
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    static String removeEmptyLines(String text) {
        String[] lines = text.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            if (line.trim().isEmpty())
                continue;
            if (sb.length() > 0)
                sb.append('\n');
            sb.append(line);
        }
        return sb.toString();
    }
}
