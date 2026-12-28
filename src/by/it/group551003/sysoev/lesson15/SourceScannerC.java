package by.it.group551003.sysoev.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;

public class SourceScannerC {

    static class FileData {
        String path;
        String text;

        FileData(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    static boolean textBlockStart(String s, int i) {
        if (!s.startsWith("\"\"\"", i)) return false;

        int j = i + 3;
        while (j < s.length() &&
                (s.charAt(j) == ' ' || s.charAt(j) == '\t' || s.charAt(j) == '\f'))
            j++;

        return j < s.length() &&
                (s.charAt(j) == '\n' || s.charAt(j) == '\r');
    }

    static String removeComments(String s) {
        StringBuilder result = new StringBuilder(s.length());
        int state = 0;
        int i = 0;

        while (i < s.length()) {
            char c = s.charAt(i);

            if (state == 0) {
                if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '/') {
                    result.append(' ');
                    i += 2;
                    while (i < s.length() &&
                            s.charAt(i) != '\n' && s.charAt(i) != '\r')
                        i++;
                } else if (c == '/' && i + 1 < s.length()
                        && s.charAt(i + 1) == '*') {
                    result.append(' ');
                    i += 2;

                    while (i < s.length()) {
                        if (s.charAt(i) == '*' && i + 1 < s.length()
                                && s.charAt(i + 1) == '/') {
                            i += 2;
                            break;
                        }
                        if (s.charAt(i) == '\n' || s.charAt(i) == '\r')
                            result.append(s.charAt(i));
                        i++;
                    }
                } else if (c == '"' && textBlockStart(s, i)) {
                    result.append("\"\"\"");
                    i += 3;
                    state = 3;
                } else if (c == '"') {
                    result.append(c);
                    i++;
                    state = 1;
                } else if (c == '\'') {
                    result.append(c);
                    i++;
                    state = 2;
                } else {
                    result.append(c);
                    i++;
                }
            } else if (state == 1 || state == 2 || state == 3) {
                if (c == '\\' && i + 1 < s.length()) {
                    result.append(c).append(s.charAt(i + 1));
                    i += 2;
                } else if (state == 3 && s.startsWith("\"\"\"", i)) {
                    result.append("\"\"\"");
                    i += 3;
                    state = 0;
                } else {
                    result.append(c);
                    i++;

                    if ((state == 1 && c == '"') ||
                            (state == 2 && c == '\''))
                        state = 0;
                }
            }
        }

        return result.toString();
    }

    static boolean keyword(String s, int i, String word) {
        if (!s.startsWith(word, i)) return false;

        int end = i + word.length();

        return end == s.length() ||
                s.charAt(end) < 33 ||
                s.charAt(end) == ';';
    }

    static String removePackageImports(String s) {
        StringBuilder result = new StringBuilder(s.length());
        int i = 0;
        int lineStart = 0;
        boolean linePrefix = true;
        int state = 0;

        while (i < s.length()) {
            char c = s.charAt(i);

            if (c == '\n' || c == '\r') {
                result.append(c);
                i++;

                if (c == '\r' && i < s.length() && s.charAt(i) == '\n') {
                    result.append('\n');
                    i++;
                }

                lineStart = result.length();
                linePrefix = true;
                continue;
            }

            if (linePrefix && c < 33) {
                result.append(c);
                i++;
                continue;
            }

            if (linePrefix) {
                if (state == 0 &&
                        (keyword(s, i, "package") || keyword(s, i, "import"))) {
                    result.setLength(lineStart);

                    int end = s.indexOf(';', i);
                    int lineEnd = s.indexOf('\n', i);
                    int crEnd = s.indexOf('\r', i);

                    if (lineEnd == -1) lineEnd = s.length();
                    if (crEnd != -1) lineEnd = Math.min(lineEnd, crEnd);

                    if (end != -1 && end < lineEnd) {
                        i = end + 1;
                        while (i < s.length() &&
                                s.charAt(i) != '\n' && s.charAt(i) != '\r')
                            i++;
                    } else {
                        i = lineEnd;
                    }

                    continue;
                }

                linePrefix = false;
            }

            if (state == 0) {
                if (c == '"' && textBlockStart(s, i)) {
                    result.append("\"\"\"");
                    i += 3;
                    state = 3;
                } else if (c == '"') {
                    result.append(c);
                    i++;
                    state = 1;
                } else if (c == '\'') {
                    result.append(c);
                    i++;
                    state = 2;
                } else {
                    result.append(c);
                    i++;
                }
            } else if (c == '\\' && i + 1 < s.length()) {
                result.append(c).append(s.charAt(i + 1));
                i += 2;
            } else if (state == 3 && s.startsWith("\"\"\"", i)) {
                result.append("\"\"\"");
                i += 3;
                state = 0;
            } else {
                result.append(c);
                i++;

                if ((state == 1 && c == '"') ||
                        (state == 2 && c == '\''))
                    state = 0;
            }
        }

        return result.toString();
    }

    static String normalize(String s) {
        StringBuilder result = new StringBuilder(s.length());
        boolean space = false;

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);

            if (c < 33) {
                if (!space) result.append(' ');
                space = true;
            } else {
                result.append(c);
                space = false;
            }
        }

        return result.toString().trim();
    }

    static boolean isCopy(String a, String b) {
        int n = a.length();
        int m = b.length();

        if (Math.abs(n - m) >= 10) return false;
        if (a.equals(b)) return true;

        int left = 0;
        while (left < n && left < m &&
                a.charAt(left) == b.charAt(left))
            left++;

        int right = 0;
        while (right < n - left && right < m - left &&
                a.charAt(n - right - 1) == b.charAt(m - right - 1))
            right++;

        int aEnd = n - right;
        int bEnd = m - right;

        n = aEnd - left;
        m = bEnd - left;

        if (n < m) {
            String t = a;
            a = b;
            b = t;

            int temp = n;
            n = m;
            m = temp;

            temp = left;
            left = left;
        }

        if (m == 0) return n < 10;

        final int LIMIT = 9;
        final int INF = 1000000;

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int j = 0; j <= Math.min(m, LIMIT); j++)
            prev[j] = j;

        if (m > LIMIT)
            prev[LIMIT + 1] = INF;

        for (int i = 1; i <= n; i++) {
            int start = Math.max(1, i - LIMIT);
            int end = Math.min(m, i + LIMIT);

            if (start == 1)
                curr[0] = i;
            else
                curr[start - 1] = INF;

            int min = INF;

            for (int j = start; j <= end; j++) {
                int cost = a.charAt(left + i - 1) ==
                        b.charAt(left + j - 1) ? 0 : 1;

                int value = Math.min(
                        prev[j] + 1,
                        Math.min(curr[j - 1] + 1, prev[j - 1] + cost)
                );

                curr[j] = value;
                min = Math.min(min, value);
            }

            if (end < m)
                curr[end + 1] = INF;

            if (min > LIMIT)
                return false;

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[m] <= LIMIT;
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<FileData> files = new ArrayList<>();

        try (var paths = Files.walk(root)) {
            var iterator = paths.iterator();

            while (iterator.hasNext()) {
                Path file = iterator.next();

                if (!file.toString().endsWith(".java"))
                    continue;

                try {
                    String text = Files.readString(file, StandardCharsets.UTF_8);

                    if (text.contains("@Test") ||
                            text.contains("org.junit.Test"))
                        continue;

                    text = removeComments(text);
                    text = removePackageImports(text);
                    text = normalize(text);

                    files.add(new FileData(
                            root.relativize(file).toString(), text
                    ));

                } catch (MalformedInputException e) {

                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        files.sort(Comparator.comparing(f -> f.path));

        int n = files.size();

        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++)
            order[i] = i;

        Arrays.sort(order, Comparator.comparingInt(
                i -> files.get(i).text.length()
        ));

        List<List<Integer>> copies = new ArrayList<>();

        for (int i = 0; i < n; i++)
            copies.add(new ArrayList<>());

        for (int i = 0; i < n; i++) {
            int a = order[i];
            int lenA = files.get(a).text.length();

            for (int j = i + 1; j < n; j++) {
                int b = order[j];
                int lenB = files.get(b).text.length();

                if (lenB - lenA >= 10)
                    break;

                if (isCopy(files.get(a).text, files.get(b).text)) {
                    copies.get(a).add(b);
                    copies.get(b).add(a);
                }
            }
        }

        for (int i = 0; i < n; i++) {
            if (!copies.get(i).isEmpty()) {
                Collections.sort(copies.get(i));

                System.out.println(files.get(i).path);

                for (int j : copies.get(i))
                    System.out.println(files.get(j).path);
            }
        }
    }
}