package by.it.group551003.sysoev.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    static class Entry {
        int size;
        String path;

        Entry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    static String removeComments(String s) {
        StringBuilder result = new StringBuilder();
        int state = 0;
        int i = 0;

        while (i < s.length()) {
            char c = s.charAt(i);

            if (state == 0) {
                if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '/') {
                    result.append(' ');
                    i += 2;
                    state = 3;
                } else if (c == '/' && i + 1 < s.length() && s.charAt(i + 1) == '*') {
                    result.append(' ');
                    i += 2;
                    state = 4;
                } else if (c == '"' && i + 2 < s.length()
                        && s.startsWith("\"\"\"", i)) {
                    int j = i + 3;
                    while (j < s.length() &&
                            (s.charAt(j) == ' ' || s.charAt(j) == '\t')) j++;

                    if (j < s.length() &&
                            (s.charAt(j) == '\n' || s.charAt(j) == '\r')) {
                        result.append("\"\"\"");
                        i += 3;
                        state = 5;
                    } else {
                        result.append(c);
                        i++;
                        state = 1;
                    }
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
            } else if (state == 1 || state == 2 || state == 5) {
                if (c == '\\' && i + 1 < s.length()) {
                    result.append(c).append(s.charAt(i + 1));
                    i += 2;
                } else if (state == 5 && s.startsWith("\"\"\"", i)) {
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
            } else if (state == 3) {
                if (c == '\n' || c == '\r') {
                    result.append(c);
                    state = 0;
                }
                i++;
            } else {
                if (c == '*' && i + 1 < s.length() && s.charAt(i + 1) == '/') {
                    i += 2;
                    state = 0;
                } else {
                    if (c == '\n' || c == '\r')
                        result.append(c);
                    i++;
                }
            }
        }

        return result.toString();
    }

    static String removePackageImports(String s) {
        StringBuilder result = new StringBuilder();
        int pos = 0;

        while (pos < s.length()) {
            int end = pos;
            while (end < s.length() &&
                    s.charAt(end) != '\n' && s.charAt(end) != '\r')
                end++;

            int next = end;
            if (next < s.length()) {
                char c = s.charAt(next++);
                if (c == '\r' && next < s.length() && s.charAt(next) == '\n')
                    next++;
            }

            int start = pos;
            while (start < end && s.charAt(start) < 33)
                start++;

            boolean remove = false;

            if (s.startsWith("package", start)) {
                int p = start + 7;
                remove = p == end || s.charAt(p) < 33 || s.charAt(p) == ';';
            }

            if (s.startsWith("import", start)) {
                int p = start + 6;
                remove = p == end || s.charAt(p) < 33 || s.charAt(p) == ';';
            }

            if (!remove)
                result.append(s, pos, next);

            pos = next;
        }

        return result.toString();
    }

    static String clean(String s) {
        StringBuilder result = new StringBuilder();
        int pos = 0;

        while (pos < s.length()) {
            int end = pos;
            while (end < s.length() &&
                    s.charAt(end) != '\n' && s.charAt(end) != '\r')
                end++;

            int next = end;
            if (next < s.length()) {
                char c = s.charAt(next++);
                if (c == '\r' && next < s.length() && s.charAt(next) == '\n')
                    next++;
            }

            boolean empty = true;
            for (int i = pos; i < end; i++) {
                if (s.charAt(i) >= 33) {
                    empty = false;
                    break;
                }
            }

            if (!empty)
                result.append(s, pos, next);

            pos = next;
        }

        int start = 0;
        int end = result.length();

        while (start < end && result.charAt(start) < 33)
            start++;

        while (end > start && result.charAt(end - 1) < 33)
            end--;

        return result.substring(start, end);
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Entry> result = new ArrayList<>();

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
                    text = clean(text);

                    int bytes = text.getBytes(StandardCharsets.UTF_8).length;
                    String path = root.relativize(file).toString();

                    result.add(new Entry(bytes, path));

                } catch (MalformedInputException e) {

                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        result.sort(Comparator.comparingInt((Entry e) -> e.size)
                .thenComparing(e -> e.path));

        for (Entry e : result)
            System.out.println(e.size + " " + e.path);
    }
}