package by.it.group551001.kondratiev.lesson15;

import java.io.File;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public class SourceScannerB {

    private record FileInfo(int size, String path) {
    }

    private static final Pattern PACKAGE_IMPORT =
            Pattern.compile("(?m)^[ \\t]*(package|import)[ \\t]+[^;]+;[ \\t]*(?:\\R|$)");

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Path.of(src);
        List<FileInfo> result = new ArrayList<>();

        try (var files = Files.walk(srcPath)) {
            files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> processFile(srcPath, path, result));
        }

        result.sort(
                Comparator.comparingInt(FileInfo::size)
                        .thenComparing(FileInfo::path)
        );

        for (FileInfo info : result) {
            System.out.println(info.size() + " " + info.path());
        }
    }

    private static void processFile(
            Path srcPath,
            Path path,
            List<FileInfo> result
    ) {
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);

            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return;
            }

            text = removePackageAndImports(text);
            text = removeComments(text);
            text = removeEmptyLines(text);
            text = trimControlCharacters(text);

            int size = text.getBytes(StandardCharsets.UTF_8).length;

            // Не заменяем разделители: на Windows путь должен содержать '\'.
            String relativePath = srcPath.relativize(path).toString();

            result.add(new FileInfo(size, relativePath));

        } catch (MalformedInputException ignored) {
            // Файл с некорректной кодировкой пропускается.
        } catch (java.io.IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String removePackageAndImports(String text) {
        return PACKAGE_IMPORT.matcher(text).replaceAll("");
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder();
        int i = 0;

        while (i < text.length()) {
            char c = text.charAt(i);

            // Строковый литерал
            if (c == '"') {
                result.append(c);
                i++;

                while (i < text.length()) {
                    char current = text.charAt(i);
                    result.append(current);
                    i++;

                    if (current == '\\' && i < text.length()) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (current == '"') {
                        break;
                    }
                }
            }
            // Символьный литерал
            else if (c == '\'') {
                result.append(c);
                i++;

                while (i < text.length()) {
                    char current = text.charAt(i);
                    result.append(current);
                    i++;

                    if (current == '\\' && i < text.length()) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (current == '\'') {
                        break;
                    }
                }
            }
            // Однострочный комментарий
            else if (c == '/' && i + 1 < text.length()
                    && text.charAt(i + 1) == '/') {
                i += 2;

                while (i < text.length()
                        && text.charAt(i) != '\n'
                        && text.charAt(i) != '\r') {
                    i++;
                }
            }
            // Многострочный комментарий
            else if (c == '/' && i + 1 < text.length()
                    && text.charAt(i + 1) == '*') {
                i += 2;

                while (i + 1 < text.length()
                        && !(text.charAt(i) == '*'
                        && text.charAt(i + 1) == '/')) {
                    i++;
                }

                if (i + 1 < text.length()) {
                    i += 2;
                }
            } else {
                result.append(c);
                i++;
            }
        }

        return result.toString();
    }

    private static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder();

        for (String line : text.split("\\R")) {
            if (!line.isBlank()) {
                result.append(line).append(System.lineSeparator());
            }
        }

        return result.toString();
    }

    private static String trimControlCharacters(String text) {
        int start = 0;
        int end = text.length();

        while (start < end && text.charAt(start) < 33) {
            start++;
        }

        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }

        return text.substring(start, end);
    }
}

