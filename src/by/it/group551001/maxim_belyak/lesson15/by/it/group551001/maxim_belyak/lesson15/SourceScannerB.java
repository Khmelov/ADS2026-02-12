package by.it.group551001.maxim_belyak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    static class FileResult {
        String relativePath;
        long size;

        FileResult(String relativePath, long size) {
            this.relativePath = relativePath;
            this.size = size;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        List<FileResult> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(Paths.get(src))) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            processFile(p, src, results);
                        } catch (MalformedInputException e) {
                            // Файл с некорректной кодировкой — пропускаем
                            System.err.println("MalformedInputException: " + p);
                        } catch (IOException e) {
                            System.err.println("Ошибка чтения: " + p + " -> " + e.getMessage());
                        }
                    });
        } catch (IOException e) {
            System.err.println("Ошибка обхода каталога: " + e.getMessage());
            return;
        }

        results.sort(Comparator.comparingLong((FileResult r) -> r.size)
                .thenComparing(r -> r.relativePath));

        for (FileResult r : results) {
            System.out.println(r.size + " " + r.relativePath);
        }
    }

    private static void processFile(Path path, String src, List<FileResult> results)
            throws IOException {

        byte[] bytes = Files.readAllBytes(path);

        // Строгое декодирование UTF-8 с обработкой MalformedInputException
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);

        String text;
        try {
            text = decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (MalformedInputException e) {
            throw e; // пробрасываем, чтобы main пропустил файл
        }

        // Пропуск тестов
        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return;
        }

        text = removePackageAndImports(text);
        text = removeComments(text);
        text = trimControlChars(text);
        text = removeEmptyLines(text);

        long size = text.getBytes(StandardCharsets.UTF_8).length;

        Path srcPath = Paths.get(src);
        Path relPath = srcPath.relativize(path);
        // НЕ заменяем разделитель — тест ожидает нативный формат ОС
        String relativePath = relPath.toString();

        results.add(new FileResult(relativePath, size));
    }

    // Удаление package и import за O(n)
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        while (i < n) {
            // начало строки
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n') i++;
            int lineEnd = i;
            if (i < n) i++; // пропускаем \n

            String line = text.substring(lineStart, lineEnd);
            String trimmed = line.trim();

            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue; // строку пропускаем
            }

            sb.append(line);
            if (lineEnd < n) sb.append('\n');
        }
        return sb.toString();
    }

    // Удаление комментариев за O(n)
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();
        boolean inString = false;
        boolean inChar = false;

        while (i < n) {
            char c = text.charAt(i);

            if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                    continue;
                }
                if (c == '"') inString = false;
                i++;
                continue;
            }

            if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                    continue;
                }
                if (c == '\'') inChar = false;
                i++;
                continue;
            }

            if (c == '"') {
                inString = true;
                sb.append(c);
                i++;
                continue;
            }

            if (c == '\'') {
                inChar = true;
                sb.append(c);
                i++;
                continue;
            }

            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);
                if (next == '/') {
                    i += 2;
                    while (i < n && text.charAt(i) != '\n') i++;
                    continue;
                }
                if (next == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                        i++;
                    }
                    i += 2;
                    continue;
                }
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    // Удаление символов с кодом <33 в начале и конце
    private static String trimControlChars(String text) {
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

    // Удаление пустых строк
    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        String[] lines = text.split("\n", -1);
        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                sb.append(line).append('\n');
            }
        }
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.deleteCharAt(sb.length() - 1);
        }
        return sb.toString();
    }
}