package by.it.a_khmelev.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerC {

    static class ProcessedFile implements Comparable<ProcessedFile> {
        String relativePath;
        String normalizedContent;

        public ProcessedFile(String relativePath, String normalizedContent) {
            this.relativePath = relativePath;
            this.normalizedContent = normalizedContent;
        }

        @Override
        public int compareTo(ProcessedFile other) {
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

        List<ProcessedFile> processedFiles = Collections.synchronizedList(new ArrayList<>());

        try (Stream<Path> pathStream = Files.walk(srcPath)) {
            Path finalSrcPath = srcPath;
            pathStream.parallel()
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            String content;
                            try {
                                byte[] bytes = Files.readAllBytes(path);
                                content = new String(bytes, StandardCharsets.UTF_8);
                            } catch (MalformedInputException e) {
                                return;
                            }

                            // 1. Проверка на тесты (@Test или org.junit.Test)
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            // 2. Удаление комментариев за O(n)
                            content = removeComments(content);

                            // 3. Удаление строк package и import
                            String[] lines = content.split("\\r?\\n");
                            StringBuilder sb = new StringBuilder();
                            for (String line : lines) {
                                String trimmed = line.trim();
                                if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                                    continue;
                                }
                                sb.append(line).append("\n");
                            }

                            // 4. Замена всех последовательностей символов с кодом < 33 на один пробел и trim()
                            String normalized = normalizeWhitespace(sb.toString());

                            String relativePath = finalSrcPath.relativize(path).toString();
                            // Нормализуем разделители путей под ОС для корректного сравнения в тестах
                            relativePath = relativePath.replace(File.separatorChar, '/');

                            processedFiles.add(new ProcessedFile(relativePath, normalized));

                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }

        // Сортируем файлы лексикографически по пути
        Collections.sort(processedFiles);

        int n = processedFiles.size();
        Map<String, Set<String>> copiesMap = new TreeMap<>();

        for (int i = 0; i < n; i++) {
            ProcessedFile f1 = processedFiles.get(i);
            for (int j = i + 1; j < n; j++) {
                ProcessedFile f2 = processedFiles.get(j);

                // Быстрая проверка по длине
                if (Math.abs(f1.normalizedContent.length() - f2.normalizedContent.length()) >= 10) {
                    continue;
                }

                int distance = levenshteinDistance(f1.normalizedContent, f2.normalizedContent, 10);
                if (distance < 10) {
                    copiesMap.computeIfAbsent(f1.relativePath, k -> new TreeSet<>()).add(f2.relativePath);
                    copiesMap.computeIfAbsent(f2.relativePath, k -> new TreeSet<>()).add(f1.relativePath);
                }
            }
        }

        // Вывод в соответствии с требованиями теста
        for (Map.Entry<String, Set<String>> entry : copiesMap.entrySet()) {
            System.out.println(entry.getKey());
            for (String copyPath : entry.getValue()) {
                System.out.println(copyPath);
            }
        }
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        while (i < len) {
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
                if (c == '*' && i + 1 < len && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    i++;
                }
                continue;
            }

            if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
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
                if (c == '\\' && i + 1 < len) {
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

            if (c == '/' && i + 1 < len) {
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

    private static String normalizeWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean spaceAdded = true;

        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!spaceAdded) {
                    sb.append(' ');
                    spaceAdded = true;
                }
            } else {
                sb.append(c);
                spaceAdded = false;
            }
        }

        int end = sb.length() - 1;
        if (end >= 0 && sb.charAt(end) == ' ') {
            sb.setLength(end);
        }

        return sb.toString();
    }

    private static int levenshteinDistance(String s1, String s2, int maxThreshold) {
        if (s1.equals(s2)) return 0;
        if (s1.length() > s2.length()) {
            String tmp = s1; s1 = s2; s2 = tmp;
        }

        int m = s1.length();
        int n = s2.length();

        if (n - m >= maxThreshold) {
            return maxThreshold;
        }

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int i = 0; i <= m; i++) {
            prev[i] = i;
        }

        for (int j = 1; j <= n; j++) {
            curr[0] = j;
            int minInCurr = j;

            char c2 = s2.charAt(j - 1);
            for (int i = 1; i <= m; i++) {
                int cost = (s1.charAt(i - 1) == c2) ? 0 : 1;
                curr[i] = Math.min(Math.min(curr[i - 1] + 1, prev[i] + 1), prev[i - 1] + cost);
                if (curr[i] < minInCurr) {
                    minInCurr = curr[i];
                }
            }

            if (minInCurr >= maxThreshold) {
                return maxThreshold;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[m];
    }
}
