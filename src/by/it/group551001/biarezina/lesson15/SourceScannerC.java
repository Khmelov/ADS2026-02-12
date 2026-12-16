package by.it.group551001.biarezina.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int MAX_DISTANCE = 10;

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        if (!Files.exists(root)) {
            return;
        }

        List<FileEntry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String content = Files.readString(p, StandardCharsets.UTF_8);

                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String processed = processContent(content);
                            String relPath = root.relativize(p).toString();
                            entries.add(new FileEntry(relPath, processed));

                        } catch (MalformedInputException ignored) {
                            // Игнорируем файлы с некорректной кодировкой
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Сортируем файлы лексикографически по пути
        entries.sort(Comparator.comparing(e -> e.path));

        int n = entries.size();
        Map<String, List<String>> copiesMap = new TreeMap<>();

        for (int i = 0; i < n; i++) {
            FileEntry e1 = entries.get(i);
            for (int j = i + 1; j < n; j++) {
                FileEntry e2 = entries.get(j);

                // 1. Быстрая проверка по разнице длин
                if (Math.abs(e1.text.length() - e2.text.length()) >= MAX_DISTANCE) {
                    continue;
                }

                // 2. Быстрая проверка по разнице частот ASCII-символов
                if (!checkCharHistogram(e1.charFreq, e2.charFreq, MAX_DISTANCE)) {
                    continue;
                }

                // 3. Ограниченное расстояние Левенштейна (с ранним выходом при >= 10)
                int dist = boundedLevenshtein(e1.text, e2.text, MAX_DISTANCE - 1);
                if (dist < MAX_DISTANCE) {
                    copiesMap.computeIfAbsent(e1.path, k -> new ArrayList<>()).add(e2.path);
                    copiesMap.computeIfAbsent(e2.path, k -> new ArrayList<>()).add(e1.path);
                }
            }
        }

        for (Map.Entry<String, List<String>> entry : copiesMap.entrySet()) {
            System.out.println(entry.getKey());
            List<String> copies = entry.getValue();
            Collections.sort(copies);
            for (String copyPath : copies) {
                System.out.println(copyPath);
            }
        }
    }

    private static String processContent(String content) {
        String withoutComments = removeComments(content);

        StringBuilder sb = new StringBuilder(withoutComments.length());
        int n = withoutComments.length();
        int i = 0;

        while (i < n) {
            int lineStart = i;
            while (i < n && withoutComments.charAt(i) != '\n' && withoutComments.charAt(i) != '\r') {
                i++;
            }
            int lineEnd = i;

            if (i < n && withoutComments.charAt(i) == '\r') {
                i++;
                if (i < n && withoutComments.charAt(i) == '\n') {
                    i++;
                }
            } else if (i < n && withoutComments.charAt(i) == '\n') {
                i++;
            }

            int firstNonSpace = lineStart;
            while (firstNonSpace < lineEnd && withoutComments.charAt(firstNonSpace) <= ' ') {
                firstNonSpace++;
            }

            if (startsWithKeyword(withoutComments, firstNonSpace, lineEnd, "package") ||
                    startsWithKeyword(withoutComments, firstNonSpace, lineEnd, "import")) {
                continue;
            }

            sb.append(withoutComments, lineStart, i);
        }

        // Заменяем последовательности символов с кодом < 33 на пробел (32) и делаем trim()
        StringBuilder flat = new StringBuilder(sb.length());
        boolean inLow = false;
        for (int j = 0; j < sb.length(); j++) {
            char c = sb.charAt(j);
            if (c < 33) {
                if (!inLow) {
                    flat.append(' ');
                    inLow = true;
                }
            } else {
                flat.append(c);
                inLow = false;
            }
        }

        return flat.toString().trim();
    }

    private static boolean startsWithKeyword(String text, int start, int end, String keyword) {
        int kwLen = keyword.length();
        if (end - start < kwLen) {
            return false;
        }
        if (!text.regionMatches(start, keyword, 0, kwLen)) {
            return false;
        }
        return end - start == kwLen || text.charAt(start + kwLen) <= ' ' || text.charAt(start + kwLen) == ';';
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n' || c == '\r') {
                    inLineComment = false;
                    sb.append(c);
                }
                i++;
            } else if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else if (c == '"') {
                    inString = false;
                    i++;
                } else {
                    i++;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else if (c == '\'') {
                    inChar = false;
                    i++;
                } else {
                    i++;
                }
            } else {
                if (c == '/' && i + 1 < n) {
                    char next = text.charAt(i + 1);
                    if (next == '/') {
                        inLineComment = true;
                        i += 2;
                    } else if (next == '*') {
                        inBlockComment = true;
                        i += 2;
                    } else {
                        sb.append(c);
                        i++;
                    }
                } else if (c == '"') {
                    inString = true;
                    sb.append(c);
                    i++;
                } else if (c == '\'') {
                    inChar = true;
                    sb.append(c);
                    i++;
                } else {
                    sb.append(c);
                    i++;
                }
            }
        }
        return sb.toString();
    }

    // Нижняя оценка числа правок по разнице частот символов
    private static boolean checkCharHistogram(int[] f1, int[] f2, int limit) {
        int posDiff = 0;
        int negDiff = 0;
        for (int i = 0; i < 128; i++) {
            int d = f1[i] - f2[i];
            if (d > 0) {
                posDiff += d;
            } else {
                negDiff -= d;
            }
            if (posDiff >= limit || negDiff >= limit) {
                return false;
            }
        }
        return true;
    }

    // Расстояние Левенштейна с ограничением полосы (threshold)
    private static int boundedLevenshtein(String s1, String s2, int threshold) {
        int len1 = s1.length();
        int len2 = s2.length();

        if (Math.abs(len1 - len2) > threshold) {
            return threshold + 1;
        }

        if (len1 > len2) {
            String tmpS = s1;
            s1 = s2;
            s2 = tmpS;
            int tmpL = len1;
            len1 = len2;
            len2 = tmpL;
        }

        int[] prev = new int[len2 + 1];
        int[] curr = new int[len2 + 1];

        int boundary = Math.min(len2, threshold) + 1;
        for (int j = 0; j < boundary; j++) {
            prev[j] = j;
        }
        Arrays.fill(prev, boundary, len2 + 1, threshold + 1);
        Arrays.fill(curr, threshold + 1);

        for (int i = 1; i <= len1; i++) {
            char c1 = s1.charAt(i - 1);
            curr[0] = i;

            int min = Math.max(1, i - threshold);
            int max = Math.min(len2, i + threshold);

            if (min > max) {
                return threshold + 1;
            }

            if (min > 1) {
                curr[min - 1] = threshold + 1;
            }

            int rowMin = threshold + 1;
            for (int j = min; j <= max; j++) {
                if (c1 == s2.charAt(j - 1)) {
                    curr[j] = prev[j - 1];
                } else {
                    curr[j] = 1 + Math.min(prev[j - 1], Math.min(curr[j - 1], prev[j]));
                }
                if (curr[j] < rowMin) {
                    rowMin = curr[j];
                }
            }

            if (rowMin > threshold) {
                return threshold + 1;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[len2];
    }

    private static class FileEntry {
        final String path;
        final String text;
        final int[] charFreq;

        FileEntry(String path, String text) {
            this.path = path;
            this.text = text;
            this.charFreq = new int[128];
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < 128) {
                    this.charFreq[c]++;
                }
            }
        }
    }
}