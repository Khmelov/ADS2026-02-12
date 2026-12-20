package by.it.group510901.pshanichny.lesson15;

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

    private static final int NORMAL = 0;
    private static final int LINE_COMMENT = 1;
    private static final int BLOCK_COMMENT = 2;
    private static final int STRING_LITERAL = 3;
    private static final int CHAR_LITERAL = 4;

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
        Path srcPath = Path.of(src);

        if (!Files.exists(srcPath)) {
            return;
        }

        List<FileEntry> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcPath)) {
            List<Path> javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();

            for (Path file : javaFiles) {
                String content = readFileIgnoringMalformed(file);

                // Пропускаем тестовые файлы до удаления импортов и комментариев
                if (content.contains("@Test") || content.contains("org.junit.Test")) {
                    continue;
                }

                String processed = processText(content);
                int byteSize = processed.getBytes(StandardCharsets.UTF_8).length;
                String relativePath = srcPath.relativize(file).toString();

                results.add(new FileEntry(byteSize, relativePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingInt((FileEntry f) -> f.size)
                .thenComparing(f -> f.relativePath));

        StringBuilder out = new StringBuilder();
        for (FileEntry entry : results) {
            out.append(entry.size).append(' ').append(entry.relativePath).append('\n');
        }
        System.out.print(out);
    }

    private static String readFileIgnoringMalformed(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // Полная обработка текста файла за O(n)
    private static String processText(String text) {
        // Шаг 1: удаляем все однострочные (//) и многострочные (/* ... */) комментарии
        String withoutComments = removeComments(text);

        // Шаг 2: удаляем package, import и пустые строки за один проход
        int len = withoutComments.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && withoutComments.charAt(i) != '\n') {
                i++;
            }
            if (i < len && withoutComments.charAt(i) == '\n') {
                i++;
            }
            int lineEnd = i;

            // Пропускаем все пробельные и управляющие символы (код < 33) в начале строки
            int pos = lineStart;
            while (pos < lineEnd && withoutComments.charAt(pos) < 33) {
                pos++;
            }

            // Если дошли до конца строки — строка пустая (или состоит только из пробелов)
            if (pos == lineEnd) {
                continue;
            }

            if (!startsWithKeyword(withoutComments, pos, lineEnd, "package")
                    && !startsWithKeyword(withoutComments, pos, lineEnd, "import")) {
                sb.append(withoutComments, lineStart, lineEnd);
            }
        }

        // Шаг 3: удаляем символы с кодом < 33 в начале и конце итогового текста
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

    // Конечный автомат для удаления комментариев за O(n) с учётом строк и символов
    private static String removeComments(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int state = NORMAL;

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);

            if (state == NORMAL) {
                if (c == '/' && i + 1 < len) {
                    char next = text.charAt(i + 1);
                    if (next == '/') {
                        state = LINE_COMMENT;
                        i++;
                        continue;
                    }
                    if (next == '*') {
                        state = BLOCK_COMMENT;
                        i++;
                        continue;
                    }
                }
                if (c == '"') {
                    state = STRING_LITERAL;
                } else if (c == '\'') {
                    state = CHAR_LITERAL;
                }
                sb.append(c);
            } else if (state == LINE_COMMENT) {
                // Сохраняем перевод строки, чтобы соседние строки кода не склеились
                if (c == '\n') {
                    sb.append('\n');
                    state = NORMAL;
                }
            } else if (state == BLOCK_COMMENT) {
                if (c == '*' && i + 1 < len && text.charAt(i + 1) == '/') {
                    state = NORMAL;
                    i++;
                }
            } else if (state == STRING_LITERAL) {
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    sb.append(text.charAt(++i));
                } else if (c == '"') {
                    state = NORMAL;
                }
            } else if (state == CHAR_LITERAL) {
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    sb.append(text.charAt(++i));
                } else if (c == '\'') {
                    state = NORMAL;
                }
            }
        }

        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int offset, int limit, String keyword) {
        int kwLen = keyword.length();
        if (offset + kwLen > limit) {
            return false;
        }
        if (!text.regionMatches(offset, keyword, 0, kwLen)) {
            return false;
        }
        if (offset + kwLen == limit) {
            return true;
        }
        char next = text.charAt(offset + kwLen);
        return next == ' ' || next == '\t' || next == '\r' || next == '\n';
    }
}