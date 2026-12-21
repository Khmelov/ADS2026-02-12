package by.it.group510901.sinyak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    // Класс для представления файла с его путем, текстом и вектором частот символов
    private static class FileInfo {
        final String path;
        final String text;
        final short[] charCounts;

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
            this.charCounts = computeCharCounts(text);
        }

        private static short[] computeCharCounts(String s) {
            short[] counts = new short[128];
            int len = s.length();
            for (int i = 0; i < len; i++) {
                char c = s.charAt(i);
                if (c < 128) {
                    counts[c]++;
                }
            }
            return counts;
        }
    }

    public static void main(String[] args) {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Path> javaFiles;
        try (Stream<Path> paths = Files.walk(root)) {
            javaFiles = paths.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        } catch (IOException e) {
            javaFiles = new ArrayList<>();
        }

        // Параллельное чтение и предварительная обработка всех файлов
        List<FileInfo> files = javaFiles.parallelStream().map(p -> {
            String content = readFileSafely(p);
            if (content == null) {
                return null;
            }

            // Исключаем тесты
            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                return null;
            }

            String processed = process(content);
            String relativePath = root.relativize(p).toString();

            return new FileInfo(relativePath, processed);
        }).filter(Objects::nonNull).collect(Collectors.toList());

        // Сортируем файлы по длине обработанного текста
        files.sort(Comparator.comparingInt(f -> f.text.length()));

        int n = files.size();

        // Карта найденных наиболее похожих копий: путь файла -> список путей его копий
        Map<String, List<String>> resultCopies = new ConcurrentHashMap<>();

        // Параллельный поиск наиболее похожих текстов для каждого файла
        IntStream.range(0, n).parallel().forEach(i -> {
            FileInfo f1 = files.get(i);
            int len1 = f1.text.length();

            int bestDist = 10; // Ищем строго расстояние < 10 (от 0 до 9)
            List<String> bestList = new ArrayList<>();

            // Поиск вправо (файлы с длиной >= len1)
            for (int j = i + 1; j < n; j++) {
                FileInfo f2 = files.get(j);
                if (f2.text.length() - len1 >= bestDist) {
                    break;
                }

                if (!isBagDistanceWithinThreshold(f1.charCounts, f2.charCounts, 2 * (bestDist - 1))) {
                    continue;
                }

                int dist = levenshteinBounded(f1.text, f2.text, bestDist - 1);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestList.clear();
                    bestList.add(f2.path);
                } else if (dist == bestDist) {
                    bestList.add(f2.path);
                }
            }

            // Поиск влево (файлы с длиной <= len1)
            for (int j = i - 1; j >= 0; j--) {
                FileInfo f2 = files.get(j);
                if (len1 - f2.text.length() >= bestDist) {
                    break;
                }

                if (!isBagDistanceWithinThreshold(f1.charCounts, f2.charCounts, 2 * (bestDist - 1))) {
                    continue;
                }

                int dist = levenshteinBounded(f1.text, f2.text, bestDist - 1);
                if (dist < bestDist) {
                    bestDist = dist;
                    bestList.clear();
                    bestList.add(f2.path);
                } else if (dist == bestDist) {
                    bestList.add(f2.path);
                }
            }

            // Если для данного текста найдены копии (число правок < 10), сохраняем их
            if (bestDist < 10 && !bestList.isEmpty()) {
                resultCopies.put(f1.path, bestList);
            }
        });

        // Сортируем файлы, имеющие копии, лексикографически по их пути
        List<String> filesWithCopies = new ArrayList<>(resultCopies.keySet());
        Collections.sort(filesWithCopies);

        // Буферизуем вывод для мгновенного вывода
        StringBuilder output = new StringBuilder();
        for (String filePath : filesWithCopies) {
            output.append(filePath).append('\n');
            List<String> copies = resultCopies.get(filePath);
            Collections.sort(copies);
            for (String copyPath : copies) {
                output.append(copyPath).append('\n');
            }
        }
        System.out.print(output);
    }

    /**
     * Быстрая проверка расстояния по мультимножествам символов (bag distance).
     */
    private static boolean isBagDistanceWithinThreshold(short[] c1, short[] c2, int threshold) {
        int diff = 0;
        for (int i = 32; i < 127; i++) {
            int d = c1[i] - c2[i];
            if (d < 0) {
                diff -= d;
            } else {
                diff += d;
            }
            if (diff > threshold) {
                return false;
            }
        }
        return true;
    }

    /**
     * Безопасное чтение файла с корректной обработкой MalformedInputException.
     */
    private static String readFileSafely(Path path) {
        try {
            return Files.readString(path);
        } catch (MalformedInputException e) {
            try {
                byte[] bytes = Files.readAllBytes(path);
                CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.IGNORE)
                        .onUnmappableCharacter(CodingErrorAction.IGNORE);
                return decoder.decode(ByteBuffer.wrap(bytes)).toString();
            } catch (IOException ex) {
                return null;
            }
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Обработка текста согласно заданию:
     * 1. Удаление комментариев за O(n).
     * 2. Удаление строк package и импортов.
     * 3. Замена последовательностей символов < 33 на один пробел (32).
     * 4. Выполнение trim().
     */
    private static String process(String text) {
        String noComments = removeComments(text);

        StringBuilder withoutImports = new StringBuilder(noComments.length());
        String[] lines = noComments.split("\r?\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            withoutImports.append(line).append('\n');
        }

        StringBuilder result = new StringBuilder(withoutImports.length());
        boolean inWhitespace = false;
        int len = withoutImports.length();

        for (int i = 0; i < len; i++) {
            char c = withoutImports.charAt(i);
            if (c < 33) {
                inWhitespace = true;
            } else {
                if (inWhitespace) {
                    if (result.length() > 0) {
                        result.append(' ');
                    }
                    inWhitespace = false;
                }
                result.append(c);
            }
        }

        return result.toString();
    }

    /**
     * Удаление комментариев конечным автоматом за O(n).
     */
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        boolean inBlockComment = false;
        boolean inLineComment = false;
        boolean inString = false;
        boolean inChar = false;

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    sb.append('\n');
                }
                i++;
            } else if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    if (c == '\n') {
                        sb.append('\n');
                    }
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = false;
                    }
                    i++;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else {
                    if (c == '\'') {
                        inChar = false;
                    }
                    i++;
                }
            } else {
                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inLineComment = true;
                    i += 2;
                } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                    inBlockComment = true;
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                    sb.append(c);
                    i++;
                }
            }
        }

        return sb.toString();
    }

    /**
     * Полосатый алгоритм вычисления расстояния Левенштейна с заданным пределом limit.
     * Если расстояние превышает limit, возвращает limit + 1.
     */
    private static int levenshteinBounded(String s1, String s2, int limit) {
        int len1 = s1.length();
        int len2 = s2.length();

        if (Math.abs(len1 - len2) > limit) { //если слово длинне другого на limit + 1
            return limit + 1;
        }

        int start = 0;
        while (start < len1 && start < len2 && s1.charAt(start) == s2.charAt(start)) {
            start++;
        }

        int end1 = len1;
        int end2 = len2;
        while (end1 > start && end2 > start && s1.charAt(end1 - 1) == s2.charAt(end2 - 1)) {
            end1--;
            end2--;
        }

        int m = end1 - start;
        int n = end2 - start;

        if (Math.abs(m - n) > limit) {
            return limit + 1;
        }
        if (m == 0) {
            return n <= limit ? n : limit + 1;
        }
        if (n == 0) {
            return m <= limit ? m : limit + 1;
        }

        String sub1, sub2;
        if (m <= n) {
            sub1 = s1.substring(start, end1);
            sub2 = s2.substring(start, end2);
        } else {
            sub1 = s2.substring(start, end2);
            sub2 = s1.substring(start, end1);
            int tmp = m;
            m = n;
            n = tmp;
        }

        // Прход массива
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int j = 0; j <= n; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= m; i++) {
            curr[0] = i;
            char c1 = sub1.charAt(i - 1);

            int from = Math.max(1, i - limit); //узкий коридор
            int to = Math.min(n, i + limit);

            if (from > 1) {
                curr[from - 1] = limit + 1;
            }

            int minInRow = (from == 1) ? curr[0] : limit + 1;

            for (int j = from; j <= to; j++) {
                char c2 = sub2.charAt(j - 1);
                int cost = (c1 == c2) ? 0 : 1;
                int val = Math.min(prev[j] + 1, Math.min(curr[j - 1] + 1, prev[j - 1] + cost));
                curr[j] = val; //минимум из трех операций
                if (val < minInRow) {
                    minInRow = val;
                }
            }

            if (to < n) {
                curr[to + 1] = limit + 1;
            }

            if (minInRow > limit) {
                return limit + 1;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[n] <= limit ? prev[n] : limit + 1;
    }
}
