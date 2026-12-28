package by.it.group510901.jalilova.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int MAX_EDITS = 9; // число правок < 10

    private record FileData(String relativePath, String normalizedText) {}

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileData> files = Collections.synchronizedList(new ArrayList<>());

        try (Stream<Path> walk = Files.walk(root)) {
            walk.parallel()
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        String content = readIgnoringMalformed(p);
                        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                            return;
                        }

                        String processed = processText(content);
                        String relPath = root.relativize(p).toString();
                        files.add(new FileData(relPath, processed));
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Сортируем все файлы лексикографически по пути
        files.sort(Comparator.comparing(FileData::relativePath));

        int n = files.size();
        // Список копий для каждого файла
        List<List<String>> copiesList = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            copiesList.add(new ArrayList<>());
        }

        // Попарное сравнение с отсечениями и параллельным вычислением
        java.util.stream.IntStream.range(0, n).parallel().forEach(i -> {
            String textA = files.get(i).normalizedText();
            int lenA = textA.length();

            for (int j = i + 1; j < n; j++) {
                String textB = files.get(j).normalizedText();
                int lenB = textB.length();

                // Отсечение 1: разница длин >= 10 гарантирует >= 10 правок
                if (Math.abs(lenA - lenB) > MAX_EDITS) {
                    continue;
                }

                // Быстрая проверка на полное совпадение (0 правок)
                if (textA.equals(textB)) {
                    synchronized (copiesList.get(i)) {
                        copiesList.get(i).add(files.get(j).relativePath());
                    }
                    synchronized (copiesList.get(j)) {
                        copiesList.get(j).add(files.get(i).relativePath());
                    }
                    continue;
                }

                // Ограниченное расстояние Левенштейна (с ранним выходом при >= 10)
                if (levenshteinWithinLimit(textA, textB, MAX_EDITS)) {
                    synchronized (copiesList.get(i)) {
                        copiesList.get(i).add(files.get(j).relativePath());
                    }
                    synchronized (copiesList.get(j)) {
                        copiesList.get(j).add(files.get(i).relativePath());
                    }
                }
            }
        });

        // Вывод результата (списки уже отсортированы лексикографически)
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < n; i++) {
            List<String> copies = copiesList.get(i);
            if (!copies.isEmpty()) {
                copies.sort(Comparator.naturalOrder());
                out.append(files.get(i).relativePath()).append('\n');
                for (String copyPath : copies) {
                    out.append(copyPath).append('\n');
                }
            }
        }
        System.out.print(out);
    }

    // Чтение файла с игнорированием MalformedInputException
    private static String readIgnoringMalformed(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String processText(String text) {
        // Удаление комментариев за O(n)
        String noComments = removeComments(text);

        // Удаление package и import, замена символов < 33 на пробел и trim()
        int n = noComments.length();
        StringBuilder sb = new StringBuilder(n);
        boolean lastWasSpace = true; // true в начале работает как левый trim()

        int i = 0;
        while (i < n) {
            int lineEnd = noComments.indexOf('\n', i);
            int nextLineStart = (lineEnd == -1) ? n : lineEnd + 1;
            int contentEnd = (lineEnd == -1) ? n : lineEnd;

            int j = i;
            while (j < contentEnd && noComments.charAt(j) <= ' ') {
                j++;
            }

            boolean isPackage = noComments.startsWith("package", j)
                    && (j + 7 == contentEnd || noComments.charAt(j + 7) <= ' ');
            boolean isImport = noComments.startsWith("import", j)
                    && (j + 6 == contentEnd || noComments.charAt(j + 6) <= ' ');

            if (!isPackage && !isImport) {
                for (int k = j; k < nextLineStart; k++) {
                    char c = noComments.charAt(k);
                    if (c < 33) {
                        if (!lastWasSpace) {
                            sb.append(' ');
                            lastWasSpace = true;
                        }
                    } else {
                        sb.append(c);
                        lastWasSpace = false;
                    }
                }
            }

            i = nextLineStart;
        }

        // Правый trim()
        if (!sb.isEmpty() && sb.charAt(sb.length() - 1) == ' ') {
            sb.setLength(sb.length() - 1);
        }

        return sb.toString();
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);

        int state = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case 0 -> {
                    if (c == '"') {
                        state = 1;
                        sb.append(c);
                    } else if (c == '\'') {
                        state = 2;
                        sb.append(c);
                    } else if (c == '/' && next == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 4;
                        i++;
                    } else {
                        sb.append(c);
                    }
                }
                case 1 -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i++;
                    } else if (c == '"') {
                        state = 0;
                    }
                }
                case 2 -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i++;
                    } else if (c == '\'') {
                        state = 0;
                    }
                }
                case 3 -> {
                    if (c == '\n') {
                        state = 0;
                        sb.append(c);
                    }
                }
                case 4 -> {
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    }
                }
            }
        }
        return sb.toString();
    }


    private static boolean levenshteinWithinLimit(String s1, String s2, int limit) {
        int len1 = s1.length();
        int len2 = s2.length();

        if (Math.abs(len1 - len2) > limit) {
            return false;
        }

        // Обрезаем совпадающие префикс и суффикс, чтобы уменьшить матрицу
        int prefix = 0;
        int minLen = Math.min(len1, len2);
        while (prefix < minLen && s1.charAt(prefix) == s2.charAt(prefix)) {
            prefix++;
        }

        int suffix = 0;
        while (suffix < (minLen - prefix)
                && s1.charAt(len1 - 1 - suffix) == s2.charAt(len2 - 1 - suffix)) {
            suffix++;
        }

        int n = len1 - prefix - suffix;
        int m = len2 - prefix - suffix;

        if (n == 0) return m <= limit;
        if (m == 0) return n <= limit;

        if (n > m) {
            String tmpS = s1; s1 = s2; s2 = tmpS;
            int tmpL = n; n = m; m = tmpL;
        }

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        int maxInit = Math.min(m, limit);
        for (int j = 0; j <= maxInit; j++) {
            prev[j] = j;
        }
        for (int j = maxInit + 1; j <= m; j++) {
            prev[j] = limit + 1;
        }

        for (int i = 1; i <= n; i++) {
            char c1 = s1.charAt(prefix + i - 1);

            int from = Math.max(1, i - limit);
            int to = Math.min(m, i + limit);
            curr[0] = i;
            if (from > 1) {
                curr[from - 1] = limit + 1;
            }
            int rowMin = limit + 1;
            for (int j = from; j <= to; j++) {
                char c2 = s2.charAt(prefix + j - 1);
                int cost = (c1 == c2) ? 0 : 1;
                int val = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                );
                curr[j] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }
            if (to < m) {
                curr[to + 1] = limit + 1;
            }
// Ранний выход: если даже на этой строке минимум > 9, дальше меньше не станет
            if (rowMin > limit) {
                return false;
            }
            int[] swap = prev;
            prev = curr;
            curr = swap;
        }
        return prev[m] <= limit;
    }
}
