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
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    private static class FileData {
        final long size;
        final String relativePath;

        FileData(long size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    private static String readFileIgnoringErrors(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String stripComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int state = 0;
        // 0: NORMAL, 1: STRING, 2: CHAR, 3: LINE_COMMENT, 4: BLOCK_COMMENT

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case 0: // NORMAL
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

                case 1: // STRING
                    sb.append(c);
                    if (c == '\\' && i + 1 < len) {
                        sb.append(text.charAt(++i));
                    } else if (c == '"') {
                        state = 0;
                    }
                    break;

                case 2: // CHAR
                    sb.append(c);
                    if (c == '\\' && i + 1 < len) {
                        sb.append(text.charAt(++i));
                    } else if (c == '\'') {
                        state = 0;
                    }
                    break;

                case 3: // LINE_COMMENT
                    if (c == '\n') {
                        sb.append('\n');
                        state = 0;
                    }
                    break;

                case 4: // BLOCK_COMMENT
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

    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            int lineStart = i;
            boolean hasVisibleChar = false;
            while (i < len && text.charAt(i) != '\n') {
                if (text.charAt(i) >= 33) {
                    hasVisibleChar = true;
                }
                i++;
            }
            if (i < len && text.charAt(i) == '\n') {
                i++;
            }
            if (hasVisibleChar) {
                sb.append(text, lineStart, i);
            }
        }
        return sb.toString();
    }

    private static String trimControlChars(String text) {
        int start = 0;
        int end = text.length() - 1;
        while (start <= end && text.charAt(start) < 33) {
            start++;
        }
        while (end >= start && text.charAt(end) < 33) {
            end--;
        }
        return start > end ? "" : text.substring(start, end + 1);
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);
        if (!Files.exists(srcPath)) {
            return;
        }

        List<FileData> results = new ArrayList<>();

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
                            cleaned = removeEmptyLines(cleaned);
                            cleaned = trimControlChars(cleaned);

                            long byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(file).toString();
                            results.add(new FileData(byteSize, relPath));
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingLong((FileData f) -> f.size)
                .thenComparing(f -> f.relativePath));

        for (FileData data : results) {
            System.out.println(data.size + " " + data.relativePath);
        }
    }
}
