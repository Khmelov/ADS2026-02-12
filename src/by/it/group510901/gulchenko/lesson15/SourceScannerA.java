package by.it.group510901.gulchenko.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

    private static class SourceFile {
        private final String path;
        private final int size;

        SourceFile(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    private static boolean startsWithKeyword(
            String text, int start, int end, String keyword
    ) {
        int next = start + keyword.length();

        return next < end
                && text.startsWith(keyword, start)
                && Character.isWhitespace(text.charAt(next));
    }

    private static String processText(String text) {
        int length = text.length();
        StringBuilder result = new StringBuilder(length);
        int position = 0;

        while (position < length) {
            int lineStart = position;

            while (position < length
                    && text.charAt(position) != '\n'
                    && text.charAt(position) != '\r') {
                position++;
            }

            int lineEnd = position;

            if (position < length && text.charAt(position) == '\r') {
                position++;
            }

            if (position < length && text.charAt(position) == '\n') {
                position++;
            }

            int contentStart = lineStart;

            while (contentStart < lineEnd
                    && text.charAt(contentStart) < 33) {
                contentStart++;
            }

            boolean declaration =
                    startsWithKeyword(text, contentStart, lineEnd, "package")
                            || startsWithKeyword(text, contentStart, lineEnd, "import");

            if (!declaration) {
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

    private static void readFile(
            Path file, Path src, List<SourceFile> results
    ) {
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);

            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return;
            }

            String processed = processText(text);

            results.add(new SourceFile(
                    src.relativize(file).toString(),
                    processed.getBytes(StandardCharsets.UTF_8).length
            ));
        } catch (MalformedInputException ignored) {
            // Файл с некорректной кодировкой пропускаем.
        } catch (IOException ignored) {
            // Продолжаем обработку остальных файлов.
        }
    }

    public static void main(String[] args) {
        Path src = Paths.get(System.getProperty("user.dir"), "src");
        List<SourceFile> results = new ArrayList<>();

        try {
            Files.walkFileTree(src, new SimpleFileVisitor<Path>() {

                @Override
                public FileVisitResult visitFile(
                        Path file, BasicFileAttributes attributes
                ) {
                    if (attributes.isRegularFile()
                            && file.getFileName().toString().endsWith(".java")) {
                        readFile(file, src, results);
                    }

                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(
                        Path file, IOException exception
                ) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            System.err.println("Не удалось обойти каталог src.");
            return;
        }

        results.sort(
                Comparator.comparingInt((SourceFile file) -> file.size)
                        .thenComparing(file -> file.path)
        );

        StringBuilder output = new StringBuilder();

        for (SourceFile file : results) {
            output.append(file.size)
                    .append(' ')
                    .append(file.path)
                    .append('\n');
        }

        System.out.print(output);
    }
}