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

public class SourceScannerA {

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

        // Если папка src не найдена в текущей директории, пробуем искать в родительской или текущей
        if (!Files.exists(srcPath)) {
            Path alternativePath = Paths.get(rootDir, "..", "src");
            if (Files.exists(alternativePath)) {
                srcPath = alternativePath.normalize();
            } else {
                // Если каталог в принципе отсутствует, завершаем работу без ошибок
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
                            List<String> lines;
                            try {
                                lines = Files.readAllLines(path, StandardCharsets.UTF_8);
                            } catch (MalformedInputException e) {
                                return;
                            }

                            // 1. Проверка на тесты
                            boolean isTest = false;
                            for (String line : lines) {
                                if (line.contains("@Test") || line.contains("org.junit.Test")) {
                                    isTest = true;
                                    break;
                                }
                            }
                            if (isTest) {
                                return;
                            }

                            // 2. Удаление package и import за O(n)
                            StringBuilder sb = new StringBuilder();
                            for (String line : lines) {
                                String trimmed = line.trim();
                                if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                                    continue;
                                }
                                sb.append(line).append("\n");
                            }

                            String content = sb.toString();

                            // 3. Удаление символов с кодом < 33 в начале и конце
                            int start = 0;
                            while (start < content.length() && content.charAt(start) < 33) {
                                start++;
                            }

                            int end = content.length() - 1;
                            while (end >= start && content.charAt(end) < 33) {
                                end--;
                            }

                            String cleanedContent = (start <= end) ? content.substring(start, end + 1) : "";

                            long sizeInBytes = cleanedContent.getBytes(StandardCharsets.UTF_8).length;
                            String relativePath = finalSrcPath.relativize(path).toString();

                            processedFiles.add(new FileInfo(sizeInBytes, relativePath));

                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }

        Collections.sort(processedFiles);

        for (FileInfo fileInfo : processedFiles) {
            System.out.println(fileInfo.sizeBytes + " " + fileInfo.relativePath);
        }
    }
}
