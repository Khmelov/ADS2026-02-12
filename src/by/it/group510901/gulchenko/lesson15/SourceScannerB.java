package by.it.group510901.gulchenko.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    private static class SourceFile {
        private final String path;
        private final int size;

        SourceFile(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0;

        while (i < text.length()) {
            char current = text.charAt(i);

            // Строки, символы и текстовые блоки копируем целиком.
            if (current == '"' || current == '\'') {
                String delimiter;

                if (text.startsWith("\"\"\"", i)) {
                    delimiter = "\"\"\"";
                } else {
                    delimiter = String.valueOf(current);
                }

                result.append(delimiter);
                i += delimiter.length();

                while (i < text.length()) {
                    if (text.charAt(i) == '\\') {
                        result.append(text.charAt(i++));

                        if (i < text.length()) {
                            result.append(text.charAt(i++));
                        }
                    } else if (text.startsWith(delimiter, i)) {
                        result.append(delimiter);
                        i += delimiter.length();
                        break;
                    } else {
                        result.append(text.charAt(i++));
                    }
                }

                continue;
            }

            if (current == '/' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);

                if (next == '/') {
                    i += 2;

                    while (i < text.length()
                            && text.charAt(i) != '\n'
                            && text.charAt(i) != '\r') {
                        i++;
                    }

                    continue;
                }

                if (next == '*') {
                    i += 2;

                    while (i < text.length()) {
                        if (text.charAt(i) == '*'
                                && i + 1 < text.length()
                                && text.charAt(i + 1) == '/') {
                            i += 2;
                            break;
                        }

                        // Сохраняем границы строк.
                        if (text.charAt(i) == '\n'
                                || text.charAt(i) == '\r') {
                            result.append(text.charAt(i));
                        }

                        i++;
                    }

                    continue;
                }
            }

            result.append(current);
            i++;
        }

        return result.toString();
    }

    private static boolean isDeclaration(String text, int start, int end,
                                         String keyword) {
        int next = start + keyword.length();

        return next < end
                && text.startsWith(keyword, start)
                && Character.isWhitespace(text.charAt(next));
    }

    private static String processText(String text) {
        text = removeComments(text);

        StringBuilder result = new StringBuilder(text.length());
        int position = 0;

        while (position < text.length()) {
            int lineStart = position;

            while (position < text.length()
                    && text.charAt(position) != '\n'
                    && text.charAt(position) != '\r') {
                position++;
            }

            int lineEnd = position;

            if (position < text.length() && text.charAt(position) == '\r') {
                position++;
            }
            if (position < text.length() && text.charAt(position) == '\n') {
                position++;
            }

            int contentStart = lineStart;

            while (contentStart < lineEnd
                    && text.charAt(contentStart) < 33) {
                contentStart++;
            }

            boolean empty = contentStart == lineEnd;

            boolean declaration =
                    isDeclaration(text, contentStart, lineEnd, "package")
                            || isDeclaration(text, contentStart, lineEnd, "import");

            if (!empty && !declaration) {
                result.append(text, lineStart, position);
            }
        }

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

    private static void readFile(Path file, Path src,
                                 List<SourceFile> results) {
        try {
            // Этот конструктор заменяет некорректные байты UTF-8,
            // поэтому MalformedInputException не возникает.
            String text = new String(
                    Files.readAllBytes(file),
                    StandardCharsets.UTF_8
            );

            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return;
            }

            String processed = processText(text);
            int size = processed.getBytes(StandardCharsets.UTF_8).length;
            String relativePath = src.relativize(file).toString();

            results.add(new SourceFile(relativePath, size));
        } catch (IOException ignored) {
            // Ошибка чтения одного файла не прерывает обработку остальных.
        }
    }

    public static void main(String[] args) {
        Path src = Paths.get(System.getProperty("user.dir"), "src");
        List<SourceFile> results = new ArrayList<>();

        try (Stream<Path> files = Files.walk(src)) {
            files.filter(Files::isRegularFile)
                    .filter(file -> file.toString().endsWith(".java"))
                    .forEach(file -> readFile(file, src, results));
        } catch (IOException e) {
            System.err.println("Не удалось прочитать каталог src.");
            return;
        }

        results.sort(
                Comparator.comparingInt((SourceFile file) -> file.size)
                        .thenComparing(file -> file.path)
        );

        for (SourceFile file : results) {
            System.out.println(file.size + " " + file.path);
        }
    }
}