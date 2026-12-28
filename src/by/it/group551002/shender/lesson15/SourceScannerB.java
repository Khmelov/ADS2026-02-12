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
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    private static class FileInfo {
        final int size;
        final String relPath;

        FileInfo(int size, String relPath) {
            this.size = size;
            this.relPath = relPath;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            String content = readFileIgnoringErrors(path);
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String cleaned = removeComments(content);
                            cleaned = removePackageAndImports(cleaned);
                            cleaned = trimControlChars(cleaned);
                            cleaned = removeEmptyLines(cleaned);
                            cleaned = trimControlChars(cleaned);

                            int byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(path).toString();
                            results.add(new FileInfo(byteSize, relPath));
                        } catch (IOException ignored) {
                        }
                    });
        }

        results.sort((a, b) -> {
            int cmp = Integer.compare(a.size, b.size);
            return cmp != 0 ? cmp : a.relPath.compareTo(b.relPath);
        });

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.relPath);
        }
    }

    private static String readFileIgnoringErrors(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int state = 0; // 0: код, 1: //, 2: /* */, 3: "...", 4: '...'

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
        return next == ' ' || next == '\t' || next == '\r' || next == '\n' || next == '*';
    }

    private static String trimControlChars(String s) {
        int start = 0;
        int end = s.length() - 1;
        while (start <= end && s.charAt(start) < 33) {
            start++;
        }
        while (end >= start && s.charAt(end) < 33) {
            end--;
        }
        return s.substring(start, end + 1);
    }

    private static String removeEmptyLines(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int i = 0;
        int n = s.length();
        while (i < n) {
            int lineEnd = s.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;
            String line = s.substring(i, lineEnd);

            boolean hasVisible = false;
            for (int j = 0; j < line.length(); j++) {
                if (line.charAt(j) >= 33) {
                    hasVisible = true;
                    break;
                }
            }

            if (hasVisible) {
                if (sb.length() > 0) sb.append('\n');
                if (!line.isEmpty() && line.charAt(line.length() - 1) == '\r') {
                    sb.append(line, 0, line.length() - 1);
                } else {
                    sb.append(line);
                }
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }
}
