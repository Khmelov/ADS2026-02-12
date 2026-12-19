package by.it.group510901.pshanichny.lesson15;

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

    private static final int NORMAL = 0;
    private static final int LINE_COMMENT = 1;
    private static final int BLOCK_COMMENT = 2;
    private static final int STRING_LITERAL = 3;
    private static final int CHAR_LITERAL = 4;

    // Копии — тексты с числом правок < 10 (то есть от 0 до 9 включительно)
    private static final int COPY_THRESHOLD = 10;
    private static final int MAX_DIST = COPY_THRESHOLD - 1;

    private static class FileData {
        final String relativePath;
        final String text;
        final List<String> copies = new ArrayList<>();

        FileData(String relativePath, String text) {
            this.relativePath = relativePath;
            this.text = text;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        if (!Files.exists(srcPath)) {
            return;
        }

        List<FileData> files = new ArrayList<>();
        int maxTextLen = 0;

        try (Stream<Path> walk = Files.walk(srcPath)) {
            List<Path> javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();

            for (Path file : javaFiles) {
                String content = readFileIgnoringMalformed(file);

                // Отсеиваем тесты до удаления импортов и комментариев
                if (content.contains("@Test") || content.contains("org.junit.Test")) {
                    continue;
                }

                String processed = processText(content);
                String relativePath = srcPath.relativize(file).toString();
                files.add(new FileData(relativePath, processed));

                if (processed.length() > maxTextLen) {
                    maxTextLen = processed.length();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Оптимизация 1: сортируем файлы по длине текста, чтобы отсекать заведомо разные пары
        files.sort(Comparator.comparingInt(f -> f.text.length()));

        // Выделяем два буфера для ДП один раз и переиспользуем на всех парах
        int[] prev = new int[maxTextLen + 1];
        int[] curr = new int[maxTextLen + 1];

        for (int i = 0; i < files.size(); i++) {
            FileData first = files.get(i);
            int lenFirst = first.text.length();

            for (int j = i + 1; j < files.size(); j++) {
                FileData second = files.get(j);

                // Разница длин >= 10 гарантирует расстояние Левенштейна >= 10, дальше проверять нет смысла
                if (second.text.length() - lenFirst >= COPY_THRESHOLD) {
                    break;
                }

                if (isCopy(first.text, second.text, prev, curr)) {
                    first.copies.add(second.relativePath);
                    second.copies.add(first.relativePath);
                }
            }
        }

        // Сортируем все файлы лексикографически по пути для итогового вывода
        files.sort(Comparator.comparing(f -> f.relativePath));

        StringBuilder out = new StringBuilder();
        for (FileData file : files) {
            if (!file.copies.isEmpty()) {
                Collections.sort(file.copies);
                out.append(file.relativePath).append('\n');
                for (String copyPath : file.copies) {
                    out.append(copyPath).append('\n');
                }
            }
        }
        System.out.print(out);
    }

    private static String readFileIgnoringMalformed(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // Очистка текста за O(n): комментарии -> package/import -> схлопывание пробелов + trim
    private static String processText(String text) {
        String withoutComments = removeComments(text);

        int len = withoutComments.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && withoutComments.charAt(i) != '\n') {
                i++;
            }
            if (i < len && withoutComments.charAt(i) == '\n') {
                i++;
            }
            int lineEnd = i;

            int pos = lineStart;
            while (pos < lineEnd && withoutComments.charAt(pos) < 33) {
                pos++;
            }

            if (pos == lineEnd) {
                continue;
            }

            if (!startsWithKeyword(withoutComments, pos, lineEnd, "package")
                    && !startsWithKeyword(withoutComments, pos, lineEnd, "import")) {
                sb.append(withoutComments, lineStart, lineEnd);
            }
        }

        // Заменяем все последовательности символов с кодом < 33 на один пробел (32) и сразу делаем trim
        StringBuilder normalized = new StringBuilder(sb.length());
        boolean pendingSpace = false;
        for (int k = 0; k < sb.length(); k++) {
            char c = sb.charAt(k);
            if (c < 33) {
                if (normalized.length() > 0) {
                    pendingSpace = true;
                }
            } else {
                if (pendingSpace) {
                    normalized.append(' ');
                    pendingSpace = false;
                }
                normalized.append(c);
            }
        }

        return normalized.toString();
    }

    // Быстрая проверка, является ли расстояние Левенштейна между a и b строго < 10
    private static boolean isCopy(String a, String b, int[] prev, int[] curr) {
        int lenA = a.length();
        int lenB = b.length();
        if (Math.abs(lenA - lenB) > MAX_DIST) {
            return false;
        }
        // Оптимизация 2: мгновенная проверка точного совпадения
        if (a.equals(b)) {
            return true;
        }

        // Оптимизация 3: отбрасываем общий префикс и общий суффикс
        int prefix = 0;
        int minLen = Math.min(lenA, lenB);
        while (prefix < minLen && a.charAt(prefix) == b.charAt(prefix)) {
            prefix++;
        }

        int endA = lenA;
        int endB = lenB;
        while (endA > prefix && endB > prefix && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }

        int n = endA - prefix;
        int m = endB - prefix;

        if (n == 0) {
            return m <= MAX_DIST;
        }
        if (m == 0) {
            return n <= MAX_DIST;
        }

        // Оптимизация 4: полосатый алгоритм Левенштейна (полоса шириной 2*MAX_DIST + 1) + ранний выход
        int inf = MAX_DIST + 1;
        int initLimit = Math.min(m, MAX_DIST);
        for (int j = 0; j <= initLimit; j++) {
            prev[j] = j;
        }
        if (MAX_DIST + 1 <= m) {
            prev[MAX_DIST + 1] = inf;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - MAX_DIST);
            int to = Math.min(m, i + MAX_DIST);

            int leftEdge;
            if (from == 1) {
                curr[0] = i;
                leftEdge = i;
            } else {
                curr[from - 1] = inf;
                leftEdge = inf;
            }

            int rowMin = leftEdge;
            char charA = a.charAt(prefix + i - 1);

            for (int j = from; j <= to; j++) {
                int cost = (charA == b.charAt(prefix + j - 1)) ? 0 : 1;
                int del = prev[j] + 1;
                int ins = curr[j - 1] + 1;
                int sub = prev[j - 1] + cost;
                int val = Math.min(sub, Math.min(del, ins));
                curr[j] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }

            if (to + 1 <= m) {
                curr[to + 1] = inf;
            }

            // Если минимум в текущей строке уже больше 9, итоговый ответ гарантированно >= 10
            if (rowMin > MAX_DIST) {
                return false;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[m] <= MAX_DIST;
    }

    // Конечный автомат для удаления комментариев за O(n)
    private static String removeComments(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int state = NORMAL;

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);

            if (state == NORMAL) {
                if (c == '/' && i + 1 < len) {
                    char next = text.charAt(i + 1);
                    if (next == '/') {
                        state = LINE_COMMENT;
                        i++;
                        continue;
                    }
                    if (next == '*') {
                        state = BLOCK_COMMENT;
                        i++;
                        continue;
                    }
                }
                if (c == '"') {
                    state = STRING_LITERAL;
                } else if (c == '\'') {
                    state = CHAR_LITERAL;
                }
                sb.append(c);
            } else if (state == LINE_COMMENT) {
                if (c == '\n') {
                    sb.append('\n');
                    state = NORMAL;
                }
            } else if (state == BLOCK_COMMENT) {
                if (c == '*' && i + 1 < len && text.charAt(i + 1) == '/') {
                    state = NORMAL;
                    i++;
                }
            } else if (state == STRING_LITERAL) {
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    sb.append(text.charAt(++i));
                } else if (c == '"') {
                    state = NORMAL;
                }
            } else if (state == CHAR_LITERAL) {
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    sb.append(text.charAt(++i));
                } else if (c == '\'') {
                    state = NORMAL;
                }
            }
        }

        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int offset, int limit, String keyword) {
        int kwLen = keyword.length();
        if (offset + kwLen > limit) {
            return false;
        }
        if (!text.regionMatches(offset, keyword, 0, kwLen)) {
            return false;
        }
        if (offset + kwLen == limit) {
            return true;
        }
        char next = text.charAt(offset + kwLen);
        return next == ' ' || next == '\t' || next == '\r' || next == '\n';
    }
}