package by.it.group551002.potyagov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    static final class Entry {
        final int size;
        final String path;

        Entry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    static boolean isServiceLine(String line) {
        String t = line.trim();
        int cut = -1;
        if (t.startsWith("package")) cut = 7;
        else if (t.startsWith("import")) cut = 6;
        if (cut < 0) return false;
        return t.length() == cut || !Character.isJavaIdentifierPart(t.charAt(cut));
    }

    static String stripServiceLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            int nl = text.indexOf('\n', i);
            int end = nl < 0 ? text.length() : nl + 1;
            if (!isServiceLine(text.substring(i, end))) sb.append(text, i, end);
            i = end;
        }
        return sb.toString();
    }

    static String stripComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int state = 0;
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            switch (state) {
                case 0 -> {
                    if (c == '"') {
                        state = 1;
                        sb.append(c);
                    } else if (c == '\'') {
                        state = 2;
                        sb.append(c);
                    } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                        state = 3;
                        i++;
                    } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                        state = 4;
                        i++;
                    } else {
                        sb.append(c);
                    }
                }
                case 1 -> {
                    sb.append(c);
                    if (c == '\\') {
                        if (i + 1 < n) sb.append(text.charAt(++i));
                    } else if (c == '"') {
                        state = 0;
                    }
                }
                case 2 -> {
                    sb.append(c);
                    if (c == '\\') {
                        if (i + 1 < n) sb.append(text.charAt(++i));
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
                    if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                        state = 0;
                        i++;
                    }
                }
                default -> {
                }
            }
        }
        return sb.toString();
    }

    static String trimLow(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    static String removeBlankLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            int nl = text.indexOf('\n', i);
            int end = nl < 0 ? text.length() : nl;
            boolean blank = true;
            for (int j = i; j < end; j++) {
                if (text.charAt(j) >= 33) {
                    blank = false;
                    break;
                }
            }
            if (!blank) {
                sb.append(text, i, end);
                if (nl >= 0 && nl + 1 < text.length()) sb.append('\n');
            }
            i = nl < 0 ? text.length() : nl + 1;
        }
        return sb.toString();
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        if (!Files.isDirectory(root)) return;
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }
        List<Entry> entries = new ArrayList<>(files.size());
        for (Path file : files) {
            String text;
            try {
                text = Files.readString(file, StandardCharsets.UTF_8);
            } catch (IOException e) {
                continue;
            }
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;
            String body = removeBlankLines(trimLow(stripComments(stripServiceLines(text))));
            entries.add(new Entry(body.getBytes(StandardCharsets.UTF_8).length, root.relativize(file).toString()));
        }
        entries.sort(Comparator.comparingInt((Entry e) -> e.size).thenComparing(e -> e.path));
        StringBuilder out = new StringBuilder();
        for (Entry e : entries) out.append(e.size).append(' ').append(e.path).append('\n');
        System.out.print(out);
    }
}
