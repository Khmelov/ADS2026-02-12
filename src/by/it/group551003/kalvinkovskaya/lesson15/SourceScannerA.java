package by.it.group551003.kalvinkovskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    public static void main(String[] args) throws IOException {
        Path srcDir = Paths.get(System.getProperty("user.dir") + File.separator + "src" + File.separator);

        if (!Files.isDirectory(srcDir))
            return;

        List<Item> items = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcDir)) {
            paths.filter(Files::isRegularFile).filter(p -> p.getFileName().toString().endsWith(".java")).forEach(p -> {
                try {
                    String text = readSafe(p);
                    if (text.contains("@Test") || text.contains("org.junit.Test"))
                        return;

                    String cleaned = trimLow(stripPackageAndImports(text));
                    int size = cleaned.getBytes(StandardCharsets.UTF_8).length;
                    String rel = srcDir.relativize(p).toString();

                    items.add(new Item(size, rel));
                } catch (IOException e) {
                }
            });
        }

        items.sort(Comparator.comparingInt((Item it) -> it.size).thenComparing(it -> it.path));

        StringBuilder out = new StringBuilder();
        for (Item it : items) {
            out.append(it.size).append(' ').append(it.path).append('\n');
        }
        System.out.print(out);
    }

    private static String readSafe(Path p) throws IOException {
        byte[] bytes = Files.readAllBytes(p);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String stripPackageAndImports(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);

        int i = 0;
        while (i < len) {
            int end = text.indexOf('\n', i);
            if (end < 0)
                end = len;

            int s = i;
            while (s < end && text.charAt(s) < 33) {
                s++;
            }

            if (!isKeywordAt(text, s, end, "package") && !isKeywordAt(text, s, end, "import"))
                sb.append(text, i, end).append('\n');

            i = end + 1;
        }
        return sb.toString();
    }

    private static boolean isKeywordAt(String s, int pos, int end, String kw) {
        int n = kw.length();
        if (pos + n > end || !s.regionMatches(pos, kw, 0, n))
            return false;
        if (pos + n == end)
            return true;
        return !Character.isJavaIdentifierPart(s.charAt(pos + n));
    }

    private static String trimLow(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) {
            start++;
        }
        while (end > start && s.charAt(end - 1) < 33) {
            end--;
        }
        return s.substring(start, end);
    }

    private static class Item {
        final int size;
        final String path;

        Item(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }
}
