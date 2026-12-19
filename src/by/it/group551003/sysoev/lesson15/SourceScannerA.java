package by.it.group551003.sysoev.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {
    static class Entry {
        int size;
        String path;

        Entry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    static String process(String s) {
        StringBuilder sb = new StringBuilder();
        int pos = 0;

        while (pos < s.length()) {
            int end = s.indexOf('\n', pos);
            if (end == -1) end = s.length();

            int start = pos;
            while (start < end && s.charAt(start) < 33) start++;

            boolean remove = s.startsWith("package", start)
                    && (start + 7 == end || s.charAt(start + 7) < 33);

            remove |= s.startsWith("import", start)
                    && (start + 6 == end || s.charAt(start + 6) < 33);

            int next = end < s.length() ? end + 1 : end;

            if (!remove) sb.append(s, pos, next);

            pos = next;
        }

        int start = 0;
        int end = sb.length();

        while (start < end && sb.charAt(start) < 33) start++;
        while (end > start && sb.charAt(end - 1) < 33) end--;

        return sb.substring(start, end);
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Entry> result = new ArrayList<>();

        try (var paths = Files.walk(root)) {
            var iterator = paths.iterator();

            while (iterator.hasNext()) {
                Path file = iterator.next();

                if (!file.toString().endsWith(".java")) continue;

                try {
                    String text = Files.readString(file, StandardCharsets.UTF_8);

                    if (text.contains("@Test") || text.contains("org.junit.Test"))
                        continue;

                    text = process(text);

                    int size = text.getBytes(StandardCharsets.UTF_8).length;
                    String path = root.relativize(file).toString();

                    result.add(new Entry(size, path));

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