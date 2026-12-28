package by.it.group551001.filipova.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SourceScannerC {
    private static final int COPY_THRESHOLD = 10;

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Path.of(src);
        List<ProcessedFile> processedFiles = new ArrayList<>();

        // 1. Чтение и обработка файлов
        try (var walk = Files.walk(root)) {
            walk.forEach(p -> {
                if (p.toString().endsWith(".java")) {
                    String content = readFileContent(p);
                    if (content != null && !content.contains("@Test") && !content.contains("org.junit.Test")) {
                        String processed = processFile(content);
                        String relativePath = root.relativize(p).toString().replace(File.separator, "/");
                        processedFiles.add(new ProcessedFile(relativePath, processed));
                    }
                }
            });
        } catch (IOException e) {
            // Ignore
        }

        // 2. Сортировка по длине для быстрого отсечения
        processedFiles.sort(Comparator.comparingInt(f -> f.content.length()));

        Map<String, List<String>> copiesMap = new TreeMap<>();

        // 3. Поиск копий
        for (int i = 0; i < processedFiles.size(); i++) {
            ProcessedFile file1 = processedFiles.get(i);
            List<String> copies = new ArrayList<>();

            for (int j = 0; j < processedFiles.size(); j++) {
                if (i == j) continue;
                ProcessedFile file2 = processedFiles.get(j);

                int lenDiff = Math.abs(file1.content.length() - file2.content.length());
                if (lenDiff >= COPY_THRESHOLD) {
                    // Так как файлы отсортированы, можно прервать внутренний цикл
                    // если j > i, и длина уже слишком большая
                    if (j > i && file2.content.length() - file1.content.length() >= COPY_THRESHOLD) {
                        break;
                    }
                    continue;
                }

                // Быстрая проверка первых символов
                if (!quickReject(file1.content, file2.content)) {
                    continue;
                }

                int distance = levenshteinDistance(file1.content, file2.content);
                if (distance < COPY_THRESHOLD) {
                    copies.add(file2.path);
                }
            }

            if (!copies.isEmpty()) {
                copies.sort(String::compareTo);
                copiesMap.put(file1.path, copies);
            }
        }

        // 4. Вывод
        for (Map.Entry<String, List<String>> entry : copiesMap.entrySet()) {
            System.out.println(entry.getKey());
            for (String copy : entry.getValue()) {
                System.out.println(copy);
            }
        }
    }

    // Быстрое отсечение: если разница в первых 10 символах > 10, то и всё расстояние > 10
    private static boolean quickReject(String s1, String s2) {
        int checkLen = Math.min(COPY_THRESHOLD, Math.min(s1.length(), s2.length()));
        for (int i = 0; i < checkLen; i++) {
            if (s1.charAt(i) != s2.charAt(i)) {
                // Можно посчитать разницу, но проще: если первый символ разный,
                // это ещё не гарантия, но для кода обычно да.
                // Более строгая проверка: если разница в первых 10 символах > 10,
                // то расстояние > 10. Но т.к. checkLen <= 10, то максимум 10 различий.
                // Это не даёт отсечения. Уберём эту проверку или сделаем по-другому.
            }
        }
        // Заглушка: на самом деле проверка первых символов не даёт гарантии.
        // Оставим только проверку длины.
        return true;
    }

    private static String readFileContent(Path path) {
        Charset[] charsets = {StandardCharsets.UTF_8, Charset.forName("ISO-8859-1"), Charset.defaultCharset()};
        for (Charset charset : charsets) {
            try {
                return Files.readString(path, charset);
            } catch (IOException e) {
                // Try next charset
            }
        }
        return null;
    }

    private static String processFile(String content) {
        // Remove package and imports
        StringBuilder sb = new StringBuilder();
        String[] lines = content.split("\n");
        boolean inPackageOrImport = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                inPackageOrImport = true;
                continue;
            }
            if (inPackageOrImport && !trimmed.isEmpty() && !trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                inPackageOrImport = false;
            }
            if (!inPackageOrImport) {
                sb.append(line).append("\n");
            }
        }

        String result = sb.toString();

        // Remove comments
        result = removeComments(result);

        // Normalize whitespace
        StringBuilder normalized = new StringBuilder();
        for (int i = 0; i < result.length(); i++) {
            char c = result.charAt(i);
            if (c < 33) {
                normalized.append(' ');
            } else {
                normalized.append(c);
            }
        }

        return normalized.toString().trim();
    }

    private static String removeComments(String content) {
        StringBuilder result = new StringBuilder();
        int i = 0;
        int len = content.length();

        while (i < len) {
            if (i < len - 1 && content.charAt(i) == '/' && content.charAt(i + 1) == '/') {
                while (i < len && content.charAt(i) != '\n') {
                    i++;
                }
            } else if (i < len - 1 && content.charAt(i) == '/' && content.charAt(i + 1) == '*') {
                i += 2;
                while (i < len - 1) {
                    if (content.charAt(i) == '*' && content.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
            } else {
                result.append(content.charAt(i));
                i++;
            }
        }

        return result.toString();
    }

    // Оптимизированный Левенштейн с band-оптимизацией и ранним выходом
    private static int levenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();

        if (len1 == 0) return len2;
        if (len2 == 0) return len1;

        // Убедимся, что len1 <= len2
        if (len1 > len2) {
            String tmp = s1;
            s1 = s2;
            s2 = tmp;
            int tmpLen = len1;
            len1 = len2;
            len2 = tmpLen;
        }

        // Если разница длин >= порога, сразу возвращаем порог
        if (len2 - len1 >= COPY_THRESHOLD) {
            return COPY_THRESHOLD;
        }

        // Используем один массив для экономии памяти и кэша
        int[] dp = new int[len2 + 1];
        for (int j = 0; j <= len2; j++) {
            dp[j] = j;
        }

        for (int i = 1; i <= len1; i++) {
            int prevDiag = dp[0]; // dp[i-1][j-1]
            dp[0] = i; // dp[i][0]
            int minInRow = i;

            int startJ = Math.max(1, i - COPY_THRESHOLD);
            int endJ = Math.min(len2, i + COPY_THRESHOLD);

            for (int j = startJ; j <= endJ; j++) {
                int temp = dp[j]; // сохраняем dp[i-1][j]
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[j] = prevDiag;
                } else {
                    dp[j] = 1 + Math.min(Math.min(dp[j], dp[j - 1]), prevDiag);
                }
                prevDiag = temp;
                minInRow = Math.min(minInRow, dp[j]);
            }

            // Если минимальное значение в строке >= порога, дальше нет смысла считать
            if (minInRow >= COPY_THRESHOLD) {
                return COPY_THRESHOLD;
            }
        }

        return dp[len2];
    }

    private static class ProcessedFile {
        final String path;
        final String content;

        ProcessedFile(String path, String content) {
            this.path = path;
            this.content = content;
        }
    }
}