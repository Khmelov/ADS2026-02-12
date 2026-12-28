package lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerA {
    static class Source {
        final String path;
        final String text;

        Source(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    static List<Source> readSources() throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Source> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String text = Files.readString(p);
                            if (!text.contains("@" + "Test") &&
                                    !text.contains("org.junit." + "Test")) {
                                files.add(new Source(root.relativize(p).toString(), text));
                            }
                        } catch (IOException ignored) {
                            // Skip unreadable or incorrectly encoded files.
                        }
                    });
        }
        return files;
    }

    static String removeImports(String text) {
        StringBuilder result = new StringBuilder();
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].stripLeading();
            if (isDirective(line, "package") || isDirective(line, "import")) {
                continue;
            }
            result.append(lines[i]);
            if (i < lines.length - 1) result.append('\n');
        }
        return result.toString();
    }

    private static boolean isDirective(String line, String word) {
        return line.startsWith(word) && line.length() > word.length()
                && Character.isWhitespace(line.charAt(word.length()));
    }

    static String trimEdges(String text) {
        int left = 0, right = text.length();
        while (left < right && text.charAt(left) < 33) left++;
        while (right > left && text.charAt(right - 1) < 33) right--;
        return text.substring(left, right);
    }

    static void printSizes(List<Source> files) {
        class Entry {
            final int size;
            final String path;
            Entry(Source source) {
                size = source.text.getBytes(StandardCharsets.UTF_8).length;
                path = source.path;
            }
        }
        List<Entry> entries = new ArrayList<>();
        for (Source file : files) entries.add(new Entry(file));
        entries.sort(Comparator.comparingInt((Entry e) -> e.size)
                .thenComparing(e -> e.path));
        for (Entry e : entries) System.out.println(e.size + " " + e.path);
    }

    public static void main(String[] args) throws IOException {
        List<Source> result = new ArrayList<>();
        for (Source file : readSources()) {
            result.add(new Source(file.path, trimEdges(removeImports(file.text))));
        }
        printSizes(result);
    }
}
// удаляю package и импорты, считаю размер файлов в байтах и сортирую.