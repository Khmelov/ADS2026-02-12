package by.it.group510902.Borisyuk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class SourceScannerA {
    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Map.Entry<Integer, String>> result;

        try (var walk = Files.walk(root)) {
            result = walk.parallel()
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .map(file -> {
                        try {
                            String text = Files.readString(file);
                            if (text.contains("@Test") || text.contains("org.junit.Test")) return null;

                            text = removePackageAndImports(text);
                            text = trimControlChars(text);

                            int byteSize = text.getBytes(StandardCharsets.UTF_8).length;
                            return Map.entry(byteSize, root.relativize(file).toString());
                        } catch (IOException ignored) {
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }

        result.sort(Comparator.<Map.Entry<Integer, String>>comparingInt(Map.Entry::getKey)
                .thenComparing(Map.Entry::getValue));

        StringBuilder out = new StringBuilder();
        for (var item : result) {
            out.append(item.getKey()).append(' ').append(item.getValue()).append('\n');
        }
        System.out.print(out);
    }

    static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int end = text.indexOf('\n', i);
            end = (end == -1) ? n : end + 1;

            int start = i;
            while (start < end && (text.charAt(start) == ' ' || text.charAt(start) == '\t')) start++;

            if (!text.startsWith("package ", start) && !text.startsWith("import ", start)) {
                sb.append(text, i, end);
            }
            i = end;
        }
        return sb.toString();
    }

    static String trimControlChars(String text) {
        int start = 0, end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }
}
