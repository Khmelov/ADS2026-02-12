package by.it.group551001.romanov.lesson15;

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
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class FileEntry {
        final int size;
        final String relativePath;

        FileEntry(int size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileEntry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String content = readIgnoringMalformed(p);
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String cleaned = cleanContent(content);
                            int byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = root.relativize(p).toString();
                            entries.add(new FileEntry(byteSize, relPath));
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        entries.sort(Comparator.comparingInt((FileEntry e) -> e.size)
                .thenComparing(e -> e.relativePath));

        StringBuilder output = new StringBuilder();
        for (FileEntry entry : entries) {
            output.append(entry.size)
                    .append(' ')
                    .append(entry.relativePath)
                    .append(System.lineSeparator());
        }
        System.out.print(output);
    }

    private static String readIgnoringMalformed(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String cleanContent(String text) {
        char[] chars = text.toCharArray();
        int n = chars.length;
        StringBuilder sb = new StringBuilder(n);

        boolean atLineStart = true;
        int lineStartSbLen = 0;
        int i = 0;

        while (i < n) {
            char c = chars[i];

            if (c == '/' && i + 1 < n && chars[i + 1] == '/') {
                while (i < n && chars[i] != '\n') {
                    sb.append(chars[i++]);
                }
                if (i < n && chars[i] == '\n') {
                    sb.append(chars[i++]);
                }
                atLineStart = true;
                lineStartSbLen = sb.length();
                continue;
            }

            if (c == '/' && i + 1 < n && chars[i + 1] == '*') {
                sb.append(chars[i++]).append(chars[i++]);
                while (i < n && !(chars[i] == '*' && i + 1 < n && chars[i + 1] == '/')) {
                    if (chars[i] == '\n') {
                        sb.append(chars[i++]);
                        atLineStart = true;
                        lineStartSbLen = sb.length();
                    } else {
                        sb.append(chars[i++]);
                        atLineStart = false;
                    }
                }
                if (i + 1 < n) {
                    sb.append(chars[i++]).append(chars[i++]);
                }
                continue;
            }

            if (c == '"' || c == '\'') {
                char quote = c;
                sb.append(chars[i++]);
                while (i < n) {
                    char ch = chars[i++];
                    sb.append(ch);
                    if (ch == '\\' && i < n) {
                        sb.append(chars[i++]);
                    } else if (ch == quote) {
                        break;
                    }
                }
                atLineStart = false;
                continue;
            }

            if (atLineStart && (startsWithKeyword(chars, i, "package") || startsWithKeyword(chars, i, "import"))) {
                sb.setLength(lineStartSbLen);
                while (i < n && chars[i] != ';') {
                    i++;
                }
                if (i < n && chars[i] == ';') {
                    i++;
                }
                while (i < n && (chars[i] == ' ' || chars[i] == '\t')) {
                    i++;
                }
                if (i < n && chars[i] == '\r') {
                    i++;
                }
                if (i < n && chars[i] == '\n') {
                    i++;
                }
                atLineStart = true;
                lineStartSbLen = sb.length();
                continue;
            }

            sb.append(c);
            if (c == '\n') {
                atLineStart = true;
                lineStartSbLen = sb.length();
            } else if (c != ' ' && c != '\t' && c != '\r') {
                atLineStart = false;
            }
            i++;
        }

        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }
        return sb.substring(start, end);
    }

    private static boolean startsWithKeyword(char[] chars, int pos, String keyword) {
        int len = keyword.length();
        if (pos + len >= chars.length) {
            return false;
        }
        for (int j = 0; j < len; j++) {
            if (chars[pos + j] != keyword.charAt(j)) {
                return false;
            }
        }
        char next = chars[pos + len];
        return next == ' ' || next == '\t' || next == '\r' || next == '\n' || next == ';';
    }
}