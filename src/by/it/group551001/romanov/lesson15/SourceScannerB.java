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

public class SourceScannerB {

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

        StringBuilder result = new StringBuilder(n);
        StringBuilder currentLine = new StringBuilder();
        boolean hasNonWhitespaceInLine = false;
        int i = 0;

        while (i < n) {
            char c = chars[i];

            // Однострочный комментарий //
            if (c == '/' && i + 1 < n && chars[i + 1] == '/') {
                i += 2;
                while (i < n && chars[i] != '\n') {
                    i++;
                }
                continue;
            }

            // Многострочный комментарий /* ... */ и Javadoc /** ... */
            if (c == '/' && i + 1 < n && chars[i + 1] == '*') {
                i += 2;
                while (i < n && !(chars[i] == '*' && i + 1 < n && chars[i + 1] == '/')) {
                    i++;
                }
                if (i + 1 < n) {
                    i += 2;
                }
                continue;
            }

            // Строковые и символьные литералы (не трогаем //, /*, package, import внутри них)
            if (c == '"' || c == '\'') {
                char quote = c;
                currentLine.append(chars[i++]);
                hasNonWhitespaceInLine = true;
                while (i < n) {
                    char ch = chars[i++];
                    currentLine.append(ch);
                    if (ch == '\\' && i < n) {
                        currentLine.append(chars[i++]);
                    } else if (ch == quote) {
                        break;
                    }
                }
                continue;
            }

            // Удаление директив package и import в начале выражения за O(n)
            if (!hasNonWhitespaceInLine
                    && (startsWithKeyword(chars, i, "package") || startsWithKeyword(chars, i, "import"))) {
                while (i < n && chars[i] != ';') {
                    i++;
                }
                if (i < n && chars[i] == ';') {
                    i++;
                }
                continue;
            }

            // Завершение строки и фильтрация пустых строк
            if (c == '\n') {
                if (hasNonWhitespaceInLine) {
                    trimTrailingCR(currentLine);
                    result.append(currentLine).append('\n');
                }
                currentLine.setLength(0);
                hasNonWhitespaceInLine = false;
                i++;
                continue;
            }

            currentLine.append(c);
            if (c >= 33) {
                hasNonWhitespaceInLine = true;
            }
            i++;
        }

        // Последняя строка файла (если не оканчивалась на \n)
        if (hasNonWhitespaceInLine) {
            trimTrailingCR(currentLine);
            result.append(currentLine);
        }

        // Удаление всех символов с кодом < 33 в начале и конце итогового текста
        int start = 0;
        int end = result.length();
        while (start < end && result.charAt(start) < 33) {
            start++;
        }
        while (end > start && result.charAt(end - 1) < 33) {
            end--;
        }
        return result.substring(start, end);
    }

    private static void trimTrailingCR(StringBuilder sb) {
        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == '\r') {
            sb.setLength(len - 1);
        }
    }

    private static boolean startsWithKeyword(char[] chars, int pos, String keyword) {
        if (pos > 0 && Character.isJavaIdentifierPart(chars[pos - 1])) {
            return false;
        }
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
        return next == ' ' || next == '\t' || next == '\r' || next == '\n' || next == ';' || next == '/';
    }
}