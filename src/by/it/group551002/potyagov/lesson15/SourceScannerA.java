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

public class SourceScannerA {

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

    static String trimLow(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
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
            String body = trimLow(stripServiceLines(text));
            entries.add(new Entry(body.getBytes(StandardCharsets.UTF_8).length, root.relativize(file).toString()));
        }
        entries.sort(Comparator.comparingInt((Entry e) -> e.size).thenComparing(e -> e.path));
        StringBuilder out = new StringBuilder();
        for (Entry e : entries) out.append(e.size).append(' ').append(e.path).append('\n');
        System.out.print(out);
    }
}
