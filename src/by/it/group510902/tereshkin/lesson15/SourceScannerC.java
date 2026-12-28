package by.it.group510902.tereshkin.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int LIMIT = 10;
    private static final int GRAM_SIZE = 10;
    private static final int MIN_INDEXED_LENGTH = 100;

    private static class FileInfo {
        final String path;
        final String text;

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) throws IOException {

        Path srcPath = Path.of(
                System.getProperty("user.dir"),
                "src"
        );

        List<FileInfo> files = new ArrayList<>();

        // Читаем Java-файлы
        try (Stream<Path> paths = Files.walk(srcPath)) {

            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            String text = Files.readString(
                                    path, StandardCharsets.UTF_8
                            );

                            // Пропускаем тесты
                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            text = removeComments(text);
                            text = removePackageAndImports(text);
                            text = normalizeText(text);

                            String relativePath = srcPath
                                    .relativize(path)
                                    .toString();

                            files.add(new FileInfo(relativePath, text));

                        } catch (MalformedInputException e) {
                            // Пропускаем файлы с неправильной кодировкой
                        } catch (IOException e) {
                            // Пропускаем недоступные файлы
                        }
                    });
        }

        // Сортируем файлы по путям
        files.sort(Comparator.comparing(f -> f.path));

        int count = files.size();

        // Для каждого файла храним индексы его копий
        List<List<Integer>> copies = new ArrayList<>(count);

        for (int i = 0; i < count; i++) {
            copies.add(new ArrayList<>());
        }

        /*
         * Индексируем все 10-символьные фрагменты.
         *
         * Ключ — хеш фрагмента.
         * Значение — номера файлов, в которых он встречается.
         */
        Map<Long, List<Integer>> index = buildIndex(files);

        // Массив для предотвращения повторной проверки кандидатов
        int[] marks = new int[count];
        int currentMark = 0;

        // Ищем похожие файлы
        for (int i = 0; i < count; i++) {

            String first = files.get(i).text;

            /*
             * Для коротких файлов используем обычный перебор.
             * Для них нельзя применить нашу фильтрацию по 10-граммам.
             */
            if (first.length() < MIN_INDEXED_LENGTH) {

                for (int j = i + 1; j < count; j++) {

                    String second = files.get(j).text;

                    if (Math.abs(first.length() - second.length()) >= LIMIT) {
                        continue;
                    }

                    if (levenshtein(first, second) < LIMIT) {
                        addCopy(copies, i, j);
                    }
                }

                continue;
            }

            /*
             * Для длинных файлов используем индекс.
             * Берём 10 непересекающихся фрагментов
             * из первых 100 символов.
             */
            currentMark++;

            List<Integer> candidates = new ArrayList<>();

            for (int start = 0; start < MIN_INDEXED_LENGTH;
                 start += GRAM_SIZE) {

                long hash = hash10(first, start);

                List<Integer> found = index.get(hash);

                if (found == null) {
                    continue;
                }

                for (int j : found) {

                    if (j <= i || marks[j] == currentMark) {
                        continue;
                    }

                    marks[j] = currentMark;

                    if (Math.abs(
                            first.length() - files.get(j).text.length()
                    ) < LIMIT) {
                        candidates.add(j);
                    }
                }
            }

            // Сохраняем лексикографический порядок путей
            Collections.sort(candidates);

            // Точная проверка расстояния Левенштейна
            for (int j : candidates) {

                String second = files.get(j).text;

                if (levenshtein(first, second) < LIMIT) {
                    addCopy(copies, i, j);
                }
            }
        }

        // Формируем результат
        StringBuilder output = new StringBuilder();

        for (int i = 0; i < count; i++) {

            if (copies.get(i).isEmpty()) {
                continue;
            }

            output.append(files.get(i).path).append('\n');

            for (int copy : copies.get(i)) {
                output.append('\t')
                        .append(files.get(copy).path)
                        .append('\n');
            }
        }

        System.out.print(output);
    }

    private static void addCopy(
            List<List<Integer>> copies, int first, int second) {

        copies.get(first).add(second);
        copies.get(second).add(first);
    }

    // Создание индекса 10-символьных фрагментов
    private static Map<Long, List<Integer>> buildIndex(
            List<FileInfo> files) {

        Map<Long, List<Integer>> index = new HashMap<>();

        for (int fileIndex = 0; fileIndex < files.size(); fileIndex++) {

            String text = files.get(fileIndex).text;

            if (text.length() < GRAM_SIZE) {
                continue;
            }

            Set<Long> usedHashes = new HashSet<>();

            long hash = hash10(text, 0);

            long power = 1;

            for (int i = 1; i < GRAM_SIZE; i++) {
                power *= 31;
            }

            for (int start = 0;
                 start <= text.length() - GRAM_SIZE;
                 start++) {

                if (usedHashes.add(hash)) {
                    index.computeIfAbsent(
                            hash, k -> new ArrayList<>()
                    ).add(fileIndex);
                }

                if (start < text.length() - GRAM_SIZE) {

                    hash = (hash
                            - text.charAt(start) * power) * 31
                            + text.charAt(start + GRAM_SIZE);
                }
            }
        }

        return index;
    }

    // Хеш 10 символов
    private static long hash10(String text, int start) {

        long hash = 0;

        for (int i = start; i < start + GRAM_SIZE; i++) {
            hash = hash * 31 + text.charAt(i);
        }

        return hash;
    }

    // Удаление комментариев
    private static String removeComments(String text) {

        StringBuilder result = new StringBuilder(text.length());

        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean inTextBlock = false;

        int i = 0;
        int length = text.length();

        while (i < length) {

            char c = text.charAt(i);

            char next = i + 1 < length ? text.charAt(i + 1) : '\0';
            char third = i + 2 < length ? text.charAt(i + 2) : '\0';

            if (inLineComment) {

                if (c == '\n') {
                    result.append(c);
                    inLineComment = false;
                }

                i++;
                continue;
            }

            if (inBlockComment) {

                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    if (c == '\n') {
                        result.append('\n');
                    }

                    i++;
                }

                continue;
            }

            if (inTextBlock) {

                if (c == '\\' && i + 1 < length) {
                    result.append(c).append(next);
                    i += 2;
                    continue;
                }

                if (c == '"' && next == '"' && third == '"') {
                    result.append("\"\"\"");
                    inTextBlock = false;
                    i += 3;
                    continue;
                }

                result.append(c);
                i++;
                continue;
            }

            // Экранированные символы внутри строк и char
            if ((inString || inChar) && c == '\\') {

                result.append(c);

                if (i + 1 < length) {
                    result.append(next);
                    i += 2;
                } else {
                    i++;
                }

                continue;
            }

            // Обычная строка или текстовый блок
            if (c == '"' && !inChar) {

                if (!inString && next == '"' && third == '"') {
                    result.append("\"\"\"");
                    inTextBlock = true;
                    i += 3;
                    continue;
                }

                inString = !inString;
                result.append(c);
                i++;
                continue;
            }

            // Символьный литерал
            if (c == '\'' && !inString) {

                inChar = !inChar;
                result.append(c);
                i++;
                continue;
            }

            // Проверяем комментарии вне строк и char
            if (!inString && !inChar) {

                if (c == '/' && next == '/') {
                    result.append(' ');
                    inLineComment = true;
                    i += 2;
                    continue;
                }

                if (c == '/' && next == '*') {
                    result.append(' ');
                    inBlockComment = true;
                    i += 2;
                    continue;
                }
            }

            result.append(c);
            i++;
        }

        return result.toString();
    }

    // Удаление package и import
    private static String removePackageAndImports(String text) {

        StringBuilder result = new StringBuilder(text.length());

        int start = 0;
        int length = text.length();

        while (start < length) {

            int end = text.indexOf('\n', start);

            if (end == -1) {
                end = length;
            }

            int lineEnd = end;

            if (lineEnd > start && text.charAt(lineEnd - 1) == '\r') {
                lineEnd--;
            }

            int first = start;

            while (first < lineEnd && text.charAt(first) <= 32) {
                first++;
            }

            if (!startsWithKeyword(text, first, lineEnd, "package")
                    && !startsWithKeyword(text, first, lineEnd, "import")) {

                result.append(text, start, end);

                if (end < length) {
                    result.append('\n');
                }
            }

            start = end + 1;
        }

        return result.toString();
    }

    private static boolean startsWithKeyword(
            String text, int start, int end, String keyword) {

        int keywordEnd = start + keyword.length();

        if (keywordEnd >= end) {
            return false;
        }

        if (!text.regionMatches(start, keyword, 0, keyword.length())) {
            return false;
        }

        return text.charAt(keywordEnd) <= 32;
    }

    // Заменяем последовательности символов < 33 одним пробелом
    private static String normalizeText(String text) {

        StringBuilder result = new StringBuilder(text.length());

        boolean previousWhitespace = false;

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            if (c < 33) {

                if (!previousWhitespace) {
                    result.append(' ');
                    previousWhitespace = true;
                }

            } else {

                result.append(c);
                previousWhitespace = false;
            }
        }

        return result.toString().trim();
    }

    // Расстояние Левенштейна с ограничением LIMIT
    private static int levenshtein(String first, String second) {

        int prefix = 0;

        // Убираем общий префикс
        while (prefix < first.length()
                && prefix < second.length()
                && first.charAt(prefix) == second.charAt(prefix)) {
            prefix++;
        }

        first = first.substring(prefix);
        second = second.substring(prefix);

        // Убираем общий суффикс
        int firstEnd = first.length();
        int secondEnd = second.length();

        while (firstEnd > 0 && secondEnd > 0
                && first.charAt(firstEnd - 1)
                == second.charAt(secondEnd - 1)) {

            firstEnd--;
            secondEnd--;
        }

        first = first.substring(0, firstEnd);
        second = second.substring(0, secondEnd);

        int n = first.length();
        int m = second.length();

        if (Math.abs(n - m) >= LIMIT) {
            return LIMIT;
        }

        if (m > n) {
            String temp = first;
            first = second;
            second = temp;

            n = first.length();
            m = second.length();
        }

        if (m == 0) {
            return n < LIMIT ? n : LIMIT;
        }

        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];

        Arrays.fill(previous, LIMIT);

        for (int j = 0; j <= Math.min(m, LIMIT - 1); j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= n; i++) {

            int from = Math.max(1, i - LIMIT + 1);
            int to = Math.min(m, i + LIMIT - 1);

            current[from - 1] = LIMIT;

            if (from == 1) {
                current[0] = i;
            }

            int rowMin = LIMIT;

            for (int j = from; j <= to; j++) {

                int cost = first.charAt(i - 1) == second.charAt(j - 1)
                        ? 0 : 1;

                int deletion = previous[j] + 1;
                int insertion = current[j - 1] + 1;
                int substitution = previous[j - 1] + cost;

                int value = Math.min(
                        LIMIT,
                        Math.min(deletion, Math.min(insertion, substitution))
                );

                current[j] = value;

                if (value < rowMin) {
                    rowMin = value;
                }
            }

            if (rowMin >= LIMIT) {
                return LIMIT;
            }

            if (to < m) {
                current[to + 1] = LIMIT;
            }

            int[] temp = previous;
            previous = current;
            current = temp;
        }

        return previous[m];
    }
}