package by.it.group510901.nekhviadovich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    // порог меньше которого файлы считаются копиями
    private static final int COPY_THRESHOLD = 10;

    // храним путь очищенный текст и массив частот символов для быстрой проверки
    private static class FileData {
        final String relativePath;
        final String processedText;
        final int[] charFreq;

        FileData(String relativePath, String processedText) {
            this.relativePath = relativePath;
            this.processedText = processedText;
            this.charFreq = buildCharFrequency(processedText);
        }

        // считаем сколько раз каждый символ встречается в тексте
        private static int[] buildCharFrequency(String s) {
            int[] freq = new int[128];
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c < 128) {
                    freq[c]++;
                }
            }
            return freq;
        }
    }

    public static void main(String[] args) {
        // получаем путь к каталогу src
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<FileData> files = new ArrayList<>();

        // собираем и очищаем все java файлы кроме тестов
        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        String content = readFileIgnoringErrors(path);
                        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                            return;
                        }

                        String cleaned = processContent(content);
                        String relPath = srcPath.relativize(path).toString();
                        files.add(new FileData(relPath, cleaned));
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // заранее сортируем файлы по пути в алфавитном порядке для красивого вывода
        files.sort(Comparator.comparing(f -> f.relativePath));

        int n = files.size();
        // матрица в которой отмечаем найденные пары копий
        boolean[][] isCopy = new boolean[n][n];

        // запускаем сравнение всех пар параллельно на всех ядрах процессора
        IntStream.range(0, n).parallel().forEach(i -> {
            FileData f1 = files.get(i);
            String s1 = f1.processedText;
            int len1 = s1.length();

            for (int j = i + 1; j < n; j++) {
                FileData f2 = files.get(j);
                String s2 = f2.processedText;
                int len2 = s2.length();

                // первая отсечка если длины отличаются на 10 и более символов это точно не копии
                if (Math.abs(len1 - len2) >= COPY_THRESHOLD) {
                    continue;
                }

                // если строки полностью совпадают сразу отмечаем их как копии
                if (s1.equals(s2)) {
                    isCopy[i][j] = true;
                    isCopy[j][i] = true;
                    continue;
                }

                // вторая отсечка проверяем разницу по количеству букв и знаков без запуска левенштейна
                if (lowerBoundByFrequency(f1.charFreq, f2.charFreq) >= COPY_THRESHOLD) {
                    continue;
                }

                // запускаем быстрый ограниченный алгоритм левенштейна
                int dist = boundedLevenshtein(s1, s2, COPY_THRESHOLD - 1);
                if (dist < COPY_THRESHOLD) {
                    isCopy[i][j] = true;
                    isCopy[j][i] = true;
                }
            }
        });

        // выводим каждый файл у которого есть копии и список его копий следом
        for (int i = 0; i < n; i++) {
            boolean hasCopies = false;
            for (int j = 0; j < n; j++) {
                if (isCopy[i][j]) {
                    if (!hasCopies) {
                        System.out.println(files.get(i).relativePath);
                        hasCopies = true;
                    }
                    System.out.println(files.get(j).relativePath);
                }
            }
        }
    }
    // считаем минимально возможное число правок по разнице частот символов
    private static int lowerBoundByFrequency(int[] freq1, int[] freq2) {
        int posDiff = 0;
        int negDiff = 0;
        for (int c = 0; c < 128; c++) {
            int diff = freq1[c] - freq2[c];
            if (diff > 0) {
                posDiff += diff;
            } else {
                negDiff -= diff;
            }
        }
        return Math.max(posDiff, negDiff);
    }

    // полосный алгоритм левенштейна который считает только узкую диагональ шириной в порог
    private static int boundedLevenshtein(String s1, String s2, int maxDist) {
        int len1 = s1.length();
        int len2 = s2.length();

        // отбрасываем одинаковое начало двух файлов
        int prefix = 0;
        int minLen = Math.min(len1, len2);
        while (prefix < minLen && s1.charAt(prefix) == s2.charAt(prefix)) {
            prefix++;
        }

        // отбрасываем одинаковый конец двух файлов
        int suffix = 0;
        while (suffix < (minLen - prefix) && s1.charAt(len1 - 1 - suffix) == s2.charAt(len2 - 1 - suffix)) {
            suffix++;
        }

        // оставляем для сравнения только отличающуюся середину
        int n = len1 - prefix - suffix;
        int m = len2 - prefix - suffix;

        if (n == 0) return m;
        if (m == 0) return n;
        if (Math.abs(n - m) > maxDist) return maxDist + 1;

        // делаем первую строку короче второй для экономии памяти
        if (n > m) {
            String tmpStr = s1; s1 = s2; s2 = tmpStr;
            int tmpLen = n; n = m; m = tmpLen;
        }

        // используем два одномерных массива вместо огромной двумерной матрицы
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        int boundary = Math.min(n, maxDist);
        for (int j = 0; j <= boundary; j++) {
            prev[j] = j;
        }
        Arrays.fill(prev, boundary + 1, n + 1, maxDist + 1);

        for (int i = 1; i <= m; i++) {
            char ch2 = s2.charAt(prefix + i - 1);
            curr[0] = i;

            // ограничиваем расчет узкой полосой вокруг главной диагонали
            int minJ = Math.max(1, i - maxDist);
            int maxJ = Math.min(n, i + maxDist);

            if (minJ > 1) {
                curr[minJ - 1] = maxDist + 1;
            }

            int minRowVal = maxDist + 1;

            for (int j = minJ; j <= maxJ; j++) {
                char ch1 = s1.charAt(prefix + j - 1);
                int cost = (ch1 == ch2) ? 0 : 1;

                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;

                int val = Math.min(Math.min(del, ins), sub);
                curr[j] = val;
                if (val < minRowVal) {
                    minRowVal = val;
                }
            }

            // если минимальное число правок в строке уже больше порога прерываем расчет досрочно
            if (minRowVal > maxDist) {
                return maxDist + 1;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[n];
    }

    private static String readFileIgnoringErrors(Path path) {
        try {
            // читаем файл в байты и декодируем с игнорированием битых последовательностей
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String processContent(String content) {
        // удаляем все комментарии за один проход
        String noComments = removeComments(content);

        int len = noComments.length();
        StringBuilder withoutHeaders = new StringBuilder(len);
        int i = 0;

        // вырезаем строки с package и import
        while (i < len) {
            int lineEnd = noComments.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = len;
            } else {
                lineEnd++;
            }

            int trimmedStart = i;
            while (trimmedStart < lineEnd && noComments.charAt(trimmedStart) <= ' ' && noComments.charAt(trimmedStart) != '\n') {
                trimmedStart++;
            }

            boolean isPackage = noComments.startsWith("package", trimmedStart)
                    && (trimmedStart + 7 < lineEnd && Character.isWhitespace(noComments.charAt(trimmedStart + 7)));
            boolean isImport = noComments.startsWith("import", trimmedStart)
                    && (trimmedStart + 6 < lineEnd && Character.isWhitespace(noComments.charAt(trimmedStart + 6)));

            if (!isPackage && !isImport) {
                withoutHeaders.append(noComments, i, lineEnd);
            }

            i = lineEnd;
        }

        // заменяем любые последовательности пробелов и переносов на один пробел и обрезаем края
        int hLen = withoutHeaders.length();
        StringBuilder result = new StringBuilder(hLen);
        boolean inWhitespace = true;

        for (int k = 0; k < hLen; k++) {
            char c = withoutHeaders.charAt(k);
            if (c < 33) {
                if (!inWhitespace) {
                    result.append(' ');
                    inWhitespace = true;
                }
            } else {
                result.append(c);
                inWhitespace = false;
            }
        }

        // убираем последний пробел если он остался в конце строки
        if (result.length() > 0 && result.charAt(result.length() - 1) == ' ') {
            result.setLength(result.length() - 1);
        }

        return result.toString();
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);
        // конечный автомат для безопасного удаления комментариев без затрагивания строк
        int state = 0;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case 0:
                    if (c == '"') {
                        state = 1;
                        out.append(c);
                    } else if (c == '\'') {
                        state = 2;
                        out.append(c);
                    } else if (c == '/' && next == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = 4;
                        i++;
                    } else {
                        out.append(c);
                    }
                    break;

                case 1:
                    out.append(c);
                    if (c == '\\' && next != '\0') {
                        out.append(next);
                        i++;
                    } else if (c == '"') {
                        state = 0;
                    }
                    break;

                case 2:
                    out.append(c);
                    if (c == '\\' && next != '\0') {
                        out.append(next);
                        i++;
                    } else if (c == '\'') {
                        state = 0;
                    }
                    break;

                case 3:
                    if (c == '\n') {
                        state = 0;
                        out.append(c);
                    }
                    break;

                case 4:
                    if (c == '*' && next == '/') {
                        state = 0;
                        i++;
                    }
                    break;
            }
        }
        return out.toString();
    }
}
