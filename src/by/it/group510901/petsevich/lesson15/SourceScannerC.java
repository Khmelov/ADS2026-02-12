package by.it.group510901.petsevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class SourceScannerC {

    private static final int COPY_LIMIT = 10;

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);
        if (!Files.isDirectory(srcPath))
            return;

        List<FileInfo> entries = new ArrayList<>();

        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (!file.getFileName().toString().endsWith(".java")) {
                    return FileVisitResult.CONTINUE;
                }

                String text;
                try {
                    byte[] bytes = Files.readAllBytes(file);
                    // new String(...) не бросает MalformedInputException:
                    // некорректные последовательности заменяются на U+FFFD
                    text = new String(bytes, StandardCharsets.UTF_8);
                } catch (IOException e) {
                    return FileVisitResult.CONTINUE;
                }

                if (text.contains("@Test") || text.contains("org.junit.Test"))
                    return FileVisitResult.CONTINUE;

                String processed = processText(text);
                entries.add(new FileInfo(file.toString(), processed));
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        int n = entries.size();
        if (n < 2) return;

        // Сортируем индексы по длине обработанного текста для быстрого отсечения по |lenA - lenB| < 10
        List<Integer> byLength = new ArrayList<>(n);
        for (int i = 0; i < n; i++)
            byLength.add(i);
        byLength.sort(Comparator.comparingInt(idx -> entries.get(idx).text.length()));

        List<String>[] copies = new List[n];
        for (int i = 0; i < n; i++)
            copies[i] = new ArrayList<>();

        for (int posA = 0; posA < n; posA++) {
            int idxA = byLength.get(posA);
            String textA = entries.get(idxA).text;
            int lenA = textA.length();
            int maxLenB = lenA + COPY_LIMIT - 1;

            for (int posB = posA + 1; posB < n; posB++) {
                int idxB = byLength.get(posB);
                String textB = entries.get(idxB).text;
                int lenB = textB.length();

                if (lenB > maxLenB) {
                    break;
                }

                if (levenshteinBounded(textA, textB, COPY_LIMIT) < COPY_LIMIT) {
                    copies[idxA].add(entries.get(idxB).path);
                    copies[idxB].add(entries.get(idxA).path);
                }
            }
        }

        Map<String, List<String>> grouped = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            if (!copies[i].isEmpty()) {
                copies[i].sort(String::compareTo);
                grouped.put(entries.get(i).path, copies[i]);
            }
        }

        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            System.out.println(entry.getKey());
            for (String copyPath : entry.getValue()) {
                System.out.println(copyPath);
            }
        }
    }

    // ================= обработка текста =================

    private static String processText(String text) {
        String s = removePackageAndImports(text);
        s = removeComments(s);
        return collapseLowCharsAndTrim(s);
    }

    /** Удаляет строку package и все импорты за O(n). */
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int end = lineEnd(text, i);
            String line = text.substring(i, end);
            String stripped = line.stripLeading();
            boolean skip = stripped.startsWith("package ") || stripped.startsWith("import ");
            if (!skip) {
                sb.append(line);
                if (end < n) {
                    sb.append('\n');
                }
            }
            i = nextLine(text, end);
        }
        return sb.toString();
    }

    /**
     * Удаляет комментарии // ... и /* ... *\/ за O(n).
     * Содержимое строковых и символьных литералов не трогается.
     */
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            if (c == '"' || c == '\'') {
                i = copyLiteral(text, i, c, sb);
                continue;
            }

            if (c == '/' && next == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;
                }
                continue;
            }

            if (c == '/' && next == '*') {
                i += 2;
                boolean closed = false;
                while (i < n - 1) {
                    if (text.charAt(i) == '*' && text.charAt(i + 1) == '/') {
                        i += 2;
                        closed = true;
                        break;
                    }
                    i++;
                }
                if (!closed) {
                    i = n;
                }
                sb.append(' ');
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /** Заменяет последовательности символов с кодом < 33 на один символ с кодом 32 и делает trim(). */
    private static String collapseLowCharsAndTrim(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        boolean inLowSeq = false;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inLowSeq) {
                    sb.append((char) 32);
                    inLowSeq = true;
                }
            } else {
                sb.append(c);
                inLowSeq = false;
            }
        }
        return sb.toString().trim();
    }

    // ================= расстояние Левенштейна =================

    /**
     * Вычисляет расстояние Левенштейна с ограничением limit:
     * если дистанция >= limit, возвращает limit.
     */
    private static int levenshteinBounded(String a, String b, int limit) {
        int lenA = a.length();
        int lenB = b.length();
        if (Math.abs(lenA - lenB) >= limit) {
            return limit;
        }
        if (lenA == 0) {
            return Math.min(lenB, limit);
        }
        if (lenB == 0) {
            return Math.min(lenA, limit);
        }

        // Обрезаем общий префикс и суффикс
        int prefix = 0;
        int minLen = Math.min(lenA, lenB);
        while (prefix < minLen && a.charAt(prefix) == b.charAt(prefix)) {
            prefix++;
        }
        if (prefix == minLen) {
            return Math.min(Math.abs(lenA - lenB), limit);
        }

        int suffix = 0;
        while (suffix < (minLen - prefix)
                && a.charAt(lenA - 1 - suffix) == b.charAt(lenB - 1 - suffix)) {
            suffix++;
        }

        int startA = prefix;
        int endA = lenA - suffix;
        int startB = prefix;
        int endB = lenB - suffix;

        int subA = endA - startA;
        int subB = endB - startB;
        if (Math.abs(subA - subB) >= limit) {
            return limit;
        }

        if (subB > subA) {
            String tmpStr = a;
            a = b;
            b = tmpStr;

            int tmpStart = startA;
            startA = startB;
            startB = tmpStart;

            int tmpLen = subA;
            subA = subB;
            subB = tmpLen;
        }

        int[] prev = new int[subB + 1];
        int[] curr = new int[subB + 1];
        for (int j = 0; j <= subB; j++) {
            prev[j] = j;
        }

        int band = limit - 1;
        for (int i = 1; i <= subA; i++) {
            curr[0] = i;
            char chA = a.charAt(startA + i - 1);

            int fromJ = Math.max(1, i - band);
            int toJ = Math.min(subB, i + band);
            if (fromJ > 1) {
                curr[fromJ - 1] = limit;
            }

            int rowMin = curr[0];
            for (int j = fromJ; j <= toJ; j++) {
                int cost = (chA == b.charAt(startB + j - 1)) ? 0 : 1;
                int val = Math.min(
                        Math.min(prev[j] + 1, curr[j - 1] + 1),
                        prev[j - 1] + cost
                );
                curr[j] = val;
                if (val < rowMin) {
                    rowMin = val;
                }
            }

            if (toJ < subB) {
                curr[toJ + 1] = limit;
            }
            if (rowMin >= limit) {
                return limit;
            }

            int[] tmp = prev;
            prev = curr;
            curr = tmp;
        }

        return Math.min(prev[subB], limit);
    }

    // ================= общие хелперы =================

    private static int lineEnd(String text, int from) {
        int n = text.length();
        int i = from;
        while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
            i++;
        }
        return i;
    }

    private static int nextLine(String text, int end) {
        int n = text.length();
        if (end >= n) {
            return n;
        }
        if (text.charAt(end) == '\r') {
            int i = end + 1;
            if (i < n && text.charAt(i) == '\n') {
                i++;
            }
            return i;
        }
        return end + 1;
    }

    private static int copyLiteral(String text, int i, char quote, StringBuilder sb) {
        int n = text.length();
        sb.append(text.charAt(i));
        i++;
        while (i < n) {
            char ch = text.charAt(i);
            sb.append(ch);
            i++;
            if (ch == '\\' && i < n) {
                sb.append(text.charAt(i));
                i++;
            } else if (ch == quote) {
                break;
            }
        }
        return i;
    }

    // ================= вспомогательный класс =================

    private static class FileInfo {
        final String path;
        final String text;

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }
}