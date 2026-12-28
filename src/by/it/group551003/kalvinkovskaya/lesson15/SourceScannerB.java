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

public class SourceScannerB {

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

                    String cleaned = processText(text);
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

    private static String processText(String text) {
        text = removeComments(text);
        text = stripPackageAndImports(text);
        text = removeEmptyLines(text);
        text = trimLow(text);

        return text;
    }


    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);

            if (c == '"') {
                result.append(c);
                i++;
                while (i < len) {
                    c = text.charAt(i);
                    result.append(c);
                    if (c == '\\') {
                        i++;
                        if (i < len)
                            result.append(text.charAt(i));
                    } else if (c == '"')
                        break;
                    i++;
                }
                i++;
            }
            else if (c == '\'') {
                result.append(c);
                i++;
                while (i < len) {
                    c = text.charAt(i);
                    result.append(c);
                    if (c == '\\') {
                        i++;
                        if (i < len)
                            result.append(text.charAt(i));
                    } else if (c == '\'')
                        break;
                    i++;
                }
                i++;
            }
            else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '/') {
                while (i < len && text.charAt(i) != '\n') {
                    i++;
                }
            }
            else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < len) {
                    if (text.charAt(i) == '*' && text.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
            }
            else {
                result.append(c);
                i++;
            }
        }

        return result.toString();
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

            if (!isKeywordAt(text, s, end, "package")
                    && !isKeywordAt(text, s, end, "import")) {
                sb.append(text, i, end).append('\n');
            }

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

    private static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            int end = text.indexOf('\n', i);
            if (end < 0)
                end = len;

            String line = text.substring(i, end);

            boolean isEmpty = true;
            for (int j = 0; j < line.length(); j++) {
                if (line.charAt(j) >= 33) {
                    isEmpty = false;
                    break;
                }
            }

            if (!isEmpty)
                result.append(line).append('\n');

            i = end + 1;
        }

        return result.toString();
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