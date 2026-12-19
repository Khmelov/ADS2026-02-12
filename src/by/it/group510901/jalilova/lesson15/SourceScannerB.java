package by.it.group510901.jalilova.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    private record FileInfo(int size, String relativePath) {}

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileInfo> results = Collections.synchronizedList(new ArrayList<>());

        try (Stream<Path> walk = Files.walk(root)) {
            walk.parallel()
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        String content = readIgnoringMalformed(p);
                        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                            return;
                        }

                        String processed = processText(content);
                        int byteSize = processed.getBytes(StandardCharsets.UTF_8).length;
                        String relPath = root.relativize(p).toString();

                        results.add(new FileInfo(byteSize, relPath));
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        results.sort(Comparator
                .comparingInt(FileInfo::size)
                .thenComparing(FileInfo::relativePath));

        for (FileInfo info : results) {
            System.out.println(info.size() + " " + info.relativePath());
        }
    }

    // Корректная обработка MalformedInputException
    private static String readIgnoringMalformed(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String processText(String text) {
        // Удаление комментариев
        String withoutComments = removeComments(text);

        // Удаление package, import и пустых строк за O(n)
        int n = withoutComments.length();
        StringBuilder sb = new StringBuilder(n);

        int i = 0;
        while (i < n) {
            int lineEnd = withoutComments.indexOf('\n', i);
            int nextLineStart = (lineEnd == -1) ? n : lineEnd + 1;
            int contentEnd = lineEnd == -1 ? n : lineEnd;
            if (contentEnd > i && withoutComments.charAt(contentEnd - 1) == '\r') {
                contentEnd--;
            }

            // Проверяем, не пустая ли строка (содержит ли символы > 32)
            int j = i;
            while (j < contentEnd && withoutComments.charAt(j) <= ' ') {
                j++;
            }

            if (j < contentEnd) { // строка не пустая
                boolean isPackage = withoutComments.startsWith("package", j)
                        && (j + 7 == contentEnd || withoutComments.charAt(j + 7) <= ' ');
                boolean isImport = withoutComments.startsWith("import", j)
                        && (j + 6 == contentEnd || withoutComments.charAt(j + 6) <= ' ');

                if (!isPackage && !isImport) {
                    sb.append(withoutComments, i, nextLineStart);
                }
            }

            i = nextLineStart;
        }

        // Удаление символов с кодом < 33 в начале и конце текста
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

    // Удаление // и /* ... */ за один проход O(n)
    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);

        int state = 0; // 0: код, "" '' // /* ... */
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case 0 -> {
                    if (c == '"') {
                        state = 1;
                        sb.append(c);
                    } else if (c == '\'') {
                        state = 2;
                        sb.append(c);
                    } else if (c == '/' && next == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 4;
                        i++;
                    } else {
                        sb.append(c);
                    }
                }
                case 1 -> { // внутри строки "..."
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i++;
                    } else if (c == '"') {
                        state = 0;
                    }
                }
                case 2 -> { // внутри символа ' '
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i++;
                    } else if (c == '\'') {
                        state = 0;
                    }
                }
                case 3 -> { // однострочный комментарий, как этот
                    if (c == '\n') {
                        state = 0;
                        sb.append(c);
                    }
                }
                case 4 -> { // многострочный комментарий /* ... */
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    }
                }
            }
        }
        return sb.toString();
    }
}
