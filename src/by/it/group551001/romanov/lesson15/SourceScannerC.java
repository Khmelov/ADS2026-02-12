package by.it.group551001.romanov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int COPY_THRESHOLD = 10; // копии при числе правок < 10 (т.е. <= 9)

    private static class FileEntry {
        final String relativePath;
        final char[] chars;
        final int[] charFreq; // гистограмма символов для быстрого отсечения за O(1)

        FileEntry(String relativePath, String normalizedText) {
            this.relativePath = relativePath;
            this.chars = normalizedText.toCharArray();
            this.charFreq = new int[129];
            for (char c : this.chars) {
                if (c < 128) {
                    this.charFreq[c]++;
                } else {
                    this.charFreq[128]++;
                }
            }
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileEntry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String content = readIgnoringMalformed(p);
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String normalized = cleanAndNormalize(content);
                            String relPath = root.relativize(p).toString();
                            entries.add(new FileEntry(relPath, normalized));
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Сортируем файлы лексикографически по пути заранее
        entries.sort(Comparator.comparing(e -> e.relativePath));

        int n = entries.size();
        @SuppressWarnings("unchecked")
        List<String>[] copies = new List[n];

        for (int i = 0; i < n; i++) {
            FileEntry first = entries.get(i);
            for (int j = i + 1; j < n; j++) {
                FileEntry second = entries.get(j);

                if (isCopy(first, second, COPY_THRESHOLD - 1)) {
                    if (copies[i] == null) {
                        copies[i] = new ArrayList<>();
                    }
                    if (copies[j] == null) {
                        copies[j] = new ArrayList<>();
                    }
                    copies[i].add(second.relativePath);
                    copies[j].add(first.relativePath);
                }
            }
        }

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (copies[i] != null && !copies[i].isEmpty()) {
                output.append(entries.get(i).relativePath).append(System.lineSeparator());
                for (String copyPath : copies[i]) {
                    output.append(copyPath).append(System.lineSeparator());
                }
            }
        }
        System.out.print(output);
    }

    private static String readIgnoringMalformed(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    /**
     * За один линейный проход O(n):
     * 1. Удаляет строку package и все импорты.
     * 2. Удаляет все комментарии (//... и /*...* /).
     * 3. Заменяет последовательности символов с кодом < 33 на один пробел (32).
     * 4. Выполняет trim().
     */
    private static String cleanAndNormalize(String text) {
        char[] chars = text.toCharArray();
        int n = chars.length;
        StringBuilder sb = new StringBuilder(n);

        boolean atStatementStart = true;
        int i = 0;

        while (i < n) {
            char c = chars[i];

            // Однострочный комментарий //
            if (c == '/' && i + 1 < n && chars[i + 1] == '/') {
                i += 2;
                while (i < n && chars[i] != '\n') {
                    i++;
                }
                continue;
            }

            // Многострочный комментарий /* ... */
            if (c == '/' && i + 1 < n && chars[i + 1] == '*') {
                i += 2;
                while (i < n && !(chars[i] == '*' && i + 1 < n && chars[i + 1] == '/')) {
                    i++;
                }
                if (i + 1 < n) {
                    i += 2;
                }
                continue;
            }

            // Строковые и символьные литералы
            if (c == '"' || c == '\'') {
                char quote = c;
                appendNormalized(sb, chars[i++]);
                while (i < n) {
                    char ch = chars[i++];
                    appendNormalized(sb, ch);
                    if (ch == '\\' && i < n) {
                        appendNormalized(sb, chars[i++]);
                    } else if (ch == quote) {
                        break;
                    }
                }
                atStatementStart = false;
                continue;
            }

            // Удаление package и import в начале выражения
            if (atStatementStart
                    && (startsWithKeyword(chars, i, "package") || startsWithKeyword(chars, i, "import"))) {
                while (i < n && chars[i] != ';') {
                    i++;
                }
                if (i < n && chars[i] == ';') {
                    i++;
                }
                atStatementStart = true;
                continue;
            }

            appendNormalized(sb, c);
            if (c == ';' || c == '{' || c == '}') {
                atStatementStart = true;
            } else if (c >= 33) {
                atStatementStart = false;
            }
            i++;
        }

        int len = sb.length();
        if (len > 0 && sb.charAt(len - 1) == ' ') {
            sb.setLength(len - 1);
        }
        return sb.toString();
    }

    private static void appendNormalized(StringBuilder sb, char c) {
        if (c < 33) {
            int len = sb.length();
            if (len > 0 && sb.charAt(len - 1) != ' ') {
                sb.append(' ');
            }
        } else {
            sb.append(c);
        }
    }

    private static boolean startsWithKeyword(char[] chars, int pos, String keyword) {
        if (pos > 0 && Character.isJavaIdentifierPart(chars[pos - 1])) {
            return false;
        }
        int len = keyword.length();
        if (pos + len >= chars.length) {
            return false;
        }
        for (int j = 0; j < len; j++) {
            if (chars[pos + j] != keyword.charAt(j)) {
                return false;
            }
        }
        char next = chars[pos + len];
        return next == ' ' || next == '\t' || next == '\r' || next == '\n' || next == ';' || next == '/';
    }

    /**
     * Многоуровневая точная проверка: является ли расстояние Левенштейна <= maxDist (9).
     */
    private static boolean isCopy(FileEntry e1, FileEntry e2, int maxDist) {
        char[] a = e1.chars;
        char[] b = e2.chars;

        // 1. Нижняя оценка по разнице длин за O(1)
        if (Math.abs(a.length - b.length) > maxDist) {
            return false;
        }

        // 2. Нижняя оценка по разнице частот символов (мультимножеств) за O(129)
        int excessA = 0;
        int excessB = 0;
        int[] freqA = e1.charFreq;
        int[] freqB = e2.charFreq;
        for (int c = 0; c < 129; c++) {
            int diff = freqA[c] - freqB[c];
            if (diff > 0) {
                excessA += diff;
                if (excessA > maxDist) {
                    return false;
                }
            } else if (diff < 0) {
                excessB -= diff;
                if (excessB > maxDist) {
                    return false;
                }
            }
        }

        // 3. Обрезаем общий префикс и общий суффикс
        int start = 0;
        int minLen = Math.min(a.length, b.length);
        while (start < minLen && a[start] == b[start]) {
            start++;
        }

        int endA = a.length;
        int endB = b.length;
        while (endA > start && endB > start && a[endA - 1] == b[endB - 1]) {
            endA--;
            endB--;
        }

        int lenA = endA - start;
        int lenB = endB - start;

        if (lenA > lenB) {
            char[] tmpArr = a;
            a = b;
            b = tmpArr;
            int tmpLen = lenA;
            lenA = lenB;
            lenB = tmpLen;
        }

        if (lenB - lenA > maxDist) {
            return false;
        }
        if (lenA == 0) {
            return lenB <= maxDist;
        }

        // 4. Полосатый алгоритм Укконена (Banded Levenshtein) с ранним выходом: O(maxDist * lenA)
        int[] prev = new int[lenB + 2];
        int[] curr = new int[lenB + 2];
        int inf = maxDist + 1;
        Arrays.fill(prev, inf);
        Arrays.fill(curr, inf);

        int initLimit = Math.min(lenB, maxDist);
        for (int j = 0; j <= initLimit; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= lenA; i++) {
            int from = Math.max(1, i - maxDist);
            int to = Math.min(lenB, i + maxDist);

            curr[from - 1] = (from == 1) ? i : inf;
            curr[to + 1] = inf;

            int rowMin = inf;
            char ca = a[start + i - 1];

            for (int j = from; j <= to; j++) {
                int cost = (ca == b[start + j - 1]) ? 0 : 1;
                int val = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                );
                curr[j] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }

            if (rowMin > maxDist) {
                return false;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[lenB] <= maxDist;
    }
}