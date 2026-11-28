package lesson15;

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
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int COPY_THRESHOLD = 10; // Число правок < 10 считается копией

    private static class FileEntry {
        final String relativePath;
        final char[] content; // Храним char[] для быстрого доступа без накладных расходов charAt()

        FileEntry(String relativePath, String content) {
            this.relativePath = relativePath;
            this.content = content.toCharArray();
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            System.err.println("Каталог src не найден: " + src);
            return;
        }

        List<FileEntry> entries = new ArrayList<>();

        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            byte[] rawBytes = Files.readAllBytes(path);
                            String rawText = decoder.decode(ByteBuffer.wrap(rawBytes)).toString();

                            if (rawText.contains("@Test") || rawText.contains("org.junit.Test")) {
                                return;
                            }

                            String normalized = normalizeContent(rawText);
                            String relPath = srcPath.relativize(path).toString();
                            entries.add(new FileEntry(relPath, normalized));
                        } catch (IOException e) {
                            // Игнорируем ошибки чтения отдельных файлов
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Сортируем файлы лексикографически по пути заранее
        entries.sort(Comparator.comparing(e -> e.relativePath));

        int n = entries.size();
        // Список найденных копий для каждого файла
        List<List<String>> copies = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            copies.add(new ArrayList<>());
        }

        // Попарное сравнение: проверяем только пары (i, j) где i < j,
        // так как расстояние Левенштейна симметрично: dist(A, B) == dist(B, A)
        for (int i = 0; i < n; i++) {
            char[] s1 = entries.get(i).content;
            for (int j = i + 1; j < n; j++) {
                char[] s2 = entries.get(j).content;

                // Быстрое отсечение: разница длин уже >= порога
                if (Math.abs(s1.length - s2.length) >= COPY_THRESHOLD) {
                    continue;
                }

                // Ограниченное расстояние Левенштейна (считаем только до maxDist = 9)
                int dist = boundedLevenshtein(s1, s2, COPY_THRESHOLD - 1);
                if (dist < COPY_THRESHOLD) {
                    copies.get(i).add(entries.get(j).relativePath);
                    copies.get(j).add(entries.get(i).relativePath);
                }
            }
        }

        // Вывод результатов (уже отсортировано лексикографически)
        for (int i = 0; i < n; i++) {
            List<String> fileCopies = copies.get(i);
            if (!fileCopies.isEmpty()) {
                System.out.println(entries.get(i).relativePath);
                for (String copyPath : fileCopies) {
                    System.out.println(copyPath);
                }
            }
        }
    }

    /**
     * Нормализует текст за линейное время O(n):
     * 1. Удаляет комментарии с учётом строковых/символьных литералов.
     * 2. Удаляет строки package и import.
     * 3. Заменяет последовательности символов с кодом < 33 на один пробел (код 32) и делает trim().
     */
    private static String normalizeContent(String text) {
        int len = text.length();
        StringBuilder noComments = new StringBuilder(len);

        final int CODE = 0;
        final int LINE_COMMENT = 1;
        final int BLOCK_COMMENT = 2;
        final int STRING_LITERAL = 3;
        final int CHAR_LITERAL = 4;

        int state = CODE;

        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case CODE:
                    if (c == '/' && next == '/') {
                        state = LINE_COMMENT;
                        i++;
                    } else if (c == '/' && next == '*') {
                        state = BLOCK_COMMENT;
                        i++;
                    } else if (c == '"') {
                        state = STRING_LITERAL;
                        noComments.append(c);
                    } else if (c == '\'') {
                        state = CHAR_LITERAL;
                        noComments.append(c);
                    } else {
                        noComments.append(c);
                    }
                    break;

                case LINE_COMMENT:
                    if (c == '\n') {
                        state = CODE;
                        noComments.append(c);
                    }
                    break;

                case BLOCK_COMMENT:
                    if (c == '*' && next == '/') {
                        state = CODE;
                        i++;
                    } else if (c == '\n') {
                        noComments.append(c);
                    }
                    break;

                case STRING_LITERAL:
                    noComments.append(c);
                    if (c == '\\' && next != '\0') {
                        noComments.append(next);
                        i++;
                    } else if (c == '"') {
                        state = CODE;
                    }
                    break;

                case CHAR_LITERAL:
                    noComments.append(c);
                    if (c == '\\' && next != '\0') {
                        noComments.append(next);
                        i++;
                    } else if (c == '\'') {
                        state = CODE;
                    }
                    break;
            }
        }

        // Удаляем package и import, одновременно сжимая пробельные символы (< 33) в один пробел (32)
        StringBuilder result = new StringBuilder(noComments.length());
        int ncLen = noComments.length();
        int lineStart = 0;
        boolean needSpace = false;

        for (int i = 0; i <= ncLen; i++) {
            if (i == ncLen || noComments.charAt(i) == '\n') {
                int firstNonSpace = lineStart;
                while (firstNonSpace < i && noComments.charAt(firstNonSpace) < 33) {
                    firstNonSpace++;
                }

                if (firstNonSpace < i) {
                    boolean isPackage = startsWithKeyword(noComments, firstNonSpace, i, "package");
                    boolean isImport = startsWithKeyword(noComments, firstNonSpace, i, "import");

                    if (!isPackage && !isImport) {
                        for (int k = firstNonSpace; k < i; k++) {
                            char c = noComments.charAt(k);
                            if (c < 33) {
                                needSpace = true;
                            } else {
                                if (needSpace && result.length() > 0) {
                                    result.append(' ');
                                }
                                result.append(c);
                                needSpace = false;
                            }
                        }
                        // Перевод строки в конце непустой строки также считается символом < 33
                        needSpace = true;
                    }
                }
                lineStart = i + 1;
            }
        }

        return result.toString();
    }

    private static boolean startsWithKeyword(StringBuilder sb, int offset, int limit, String keyword) {
        int kwLen = keyword.length();
        if (limit - offset < kwLen) {
            return false;
        }
        for (int j = 0; j < kwLen; j++) {
            if (sb.charAt(offset + j) != keyword.charAt(j)) {
                return false;
            }
        }
        return (offset + kwLen == limit) || (sb.charAt(offset + kwLen) < 33);
    }


    private static int boundedLevenshtein(char[] s1, char[] s2, int maxDist) {
        int n = s1.length;
        int m = s2.length;

        if (Math.abs(n - m) > maxDist) {
            return maxDist + 1;
        }

        // Гарантируем, что s1 — более короткая строка для экономии памяти
        if (n > m) {
            char[] tmp = s1;
            s1 = s2;
            s2 = tmp;
            int tmpLen = n;
            n = m;
            m = tmpLen;
        }

        // Пропускаем общий префикс за O(min(n, m))
        int prefixLen = 0;
        while (prefixLen < n && s1[prefixLen] == s2[prefixLen]) {
            prefixLen++;
        }
// Пропускаем общий суффикс
        int suffixLen = 0;
        while (suffixLen < (n - prefixLen) && s1[n - 1 - suffixLen] == s2[m - 1 - suffixLen]) {
            suffixLen++;
        }
        n -= (prefixLen + suffixLen);
        m -= (prefixLen + suffixLen);
        if (n == 0) {
            return m;
        }
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            prev[i] = i;
        }
        final int INF = maxDist + 1;
        for (int j = 1; j <= m; j++) {
            char c2 = s2[prefixLen + j - 1];
// Вычисляем диагональную полосу шириной (2 * maxDist + 1)
            int from = Math.max(1, j - maxDist);
            int to = Math.min(n, j + maxDist);
            if (from > to) {
                return INF;
            }
// Границы вне полосы заполняем значением INF
            if (from > 1) {
                curr[from - 1] = INF;
            } else {
                curr[0] = j;
            }
            int minInRow = INF;
            for (int i = from; i <= to; i++) {
                int cost = (s1[prefixLen + i - 1] == c2) ? 0 : 1;
                int del = prev[i] + 1;
                int ins = curr[i - 1] + 1;
                int sub = prev[i - 1] + cost;
                int val = Math.min(Math.min(del, ins), sub);
                curr[i] = val;
                if (val < minInRow) {
                    minInRow = val;
                }
            }
            if (to < n) {
                curr[to + 1] = INF;
            }
// Ранний выход: если минимальное значение в строке уже превысило порог
            if (minInRow > maxDist) {
                return INF;
            }
            int[] swap = prev;
            prev = curr;
            curr = swap;
        }
        return prev[n];
    }
}
