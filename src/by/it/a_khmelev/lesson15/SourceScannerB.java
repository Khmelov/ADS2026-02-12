package by.it.a_khmelev.lesson15;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    static class FileInfo implements Comparable<FileInfo> {
        long sizeBytes;
        String relativePath;

        public FileInfo(long sizeBytes, String relativePath) {
            this.sizeBytes = sizeBytes;
            this.relativePath = relativePath;
        }

        @Override
        public int compareTo(FileInfo other) {
            if (this.sizeBytes != other.sizeBytes) {
                return Long.compare(this.sizeBytes, other.sizeBytes);
            }
            return this.relativePath.compareTo(other.relativePath);
        }
    }

    public static void main(String[] args) {
        String rootDir = System.getProperty("user.dir");
        Path srcPath = Paths.get(rootDir, "src");

        if (!Files.exists(srcPath)) {
            Path alternativePath = Paths.get(rootDir, "..", "src");
            if (Files.exists(alternativePath)) {
                srcPath = alternativePath.normalize();
            } else {
                return;
            }
        }

        List<FileInfo> processedFiles = new ArrayList<>();

        try (Stream<Path> pathStream = Files.walk(srcPath)) {
            Path finalSrcPath = srcPath;
            pathStream.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            String content;
                            try {
                                byte[] bytes = Files.readAllBytes(path);
                                content = new String(bytes, StandardCharsets.UTF_8);
                            } catch (MalformedInputException e) {
                                // Корректно игнорируем файлы с неверной кодировкой
                                return;
                            }

                            // 1. Проверка на тесты
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            // 2. Удаление комментариев за O(n) с учетом строковых литералов и символов
                            content = removeComments(content);

                            // 3. Построчная обработка: удаление package, import и пустых строк
                            String[] lines = content.split("\\r?\\n");
                            StringBuilder sb = new StringBuilder();
                            for (String line : lines) {
                                String trimmed = line.trim();
                                // Удаляем package и import
                                if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                                    continue;
                                }
                                // Удаляем пустые строки
                                if (trimmed.isEmpty()) {
                                    continue;
                                }
                                sb.append(line).append("\n");
                            }

                            String processed = sb.toString();

                            // 4. Удаление всех символов с кодом < 33 в начале и конце текста
                            int start = 0;
                            while (start < processed.length() && processed.charAt(start) < 33) {
                                start++;
                            }

                            int end = processed.length() - 1;
                            while (end >= start && processed.charAt(end) < 33) {
                                end--;
                            }

                            String cleanedContent = (start <= end) ? processed.substring(start, end + 1) : "";

                            long sizeInBytes = cleanedContent.getBytes(StandardCharsets.UTF_8).length;
                            String relativePath = finalSrcPath.relativize(path).toString();

                            processedFiles.add(new FileInfo(sizeInBytes, relativePath));

                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }

        // Сортируем: сначала по размеру, затем лексикографически по пути
        Collections.sort(processedFiles);

        for (FileInfo fileInfo : processedFiles) {
            System.out.println(fileInfo.sizeBytes + " " + fileInfo.relativePath);
        }
    }

    /**
     * Удаляет все однострочные и многострочные комментарии за O(n),
     * корректно игнорируя символы внутри строковых и символьных литералов.
     */
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n' || c == '\r') {
                    inLineComment = false;
                    sb.append(c);
                }
                i++;
                continue;
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    i++;
                }
                continue;
            }

            if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                    continue;
                }
                if (c == '"') {
                    inString = false;
                }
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
                if (c == '\'') {
                    inChar = false;
                }
                i++;
                continue;
            }

            // Проверяем начало комментариев или литералов
            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);
                if (next == '/') {
                    inLineComment = true;
                    i += 2;
                    continue;
                } else if (next == '*') {
                    inBlockComment = true;
                    i += 2;
                    continue;
                }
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

            sb.append(c);
            i++;
        }

        return sb.toString();
    }
}

