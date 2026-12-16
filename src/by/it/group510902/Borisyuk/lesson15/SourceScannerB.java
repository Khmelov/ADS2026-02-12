package by.it.group510902.Borisyuk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SourceScannerB {
    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Map.Entry<Integer, String>> result = new ArrayList<>();

        try (var walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(file -> {
                        try {
                            String text = Files.readString(file);
                            if (text.contains("@Test") || text.contains("org.junit.Test")) return;

                            text = SourceScannerA.removePackageAndImports(text);
                            text = removeComments(text);
                            text = removeEmptyLines(text);
                            text = SourceScannerA.trimControlChars(text);

                            int byteSize = text.getBytes(StandardCharsets.UTF_8).length;
                            result.add(Map.entry(byteSize, root.relativize(file).toString()));
                        } catch (IOException ignored) {
                        }
                    });
        }

        result.sort(Comparator.<Map.Entry<Integer, String>>comparingInt(Map.Entry::getKey)
                .thenComparing(Map.Entry::getValue));

        StringBuilder out = new StringBuilder();
        for (var item : result) {
            out.append(item.getKey()).append(' ').append(item.getValue()).append('\n');
        }
        System.out.print(out);
    }

    static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int state = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char next = (i + 1 < text.length()) ? text.charAt(i + 1) : 0;

            if (state == 0) {
                if (c == '/' && next == '/') { state = 1; i++; }
                else if (c == '/' && next == '*') { state = 2; i++; }
                else {
                    if (c == '"') state = 3;
                    else if (c == '\'') state = 4;
                    sb.append(c);
                }
            } else if (state == 1) {
                if (c == '\n') { state = 0; sb.append(c); }
            } else if (state == 2) {
                if (c == '*' && next == '/') { state = 0; i++; }
                else if (c == '\n') sb.append(c);
            } else {
                sb.append(c);
                if (c == '\\' && next != 0) { sb.append(next); i++; }
                else if ((state == 3 && c == '"') || (state == 4 && c == '\'')) state = 0;
            }
        }
        return sb.toString();
    }

    static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int end = text.indexOf('\n', i);
            end = (end == -1) ? n : end + 1;

            boolean isEmpty = true;
            for (int j = i; j < end; j++) {
                if (text.charAt(j) > ' ') { isEmpty = false; break; }
            }
            if (!isEmpty) sb.append(text, i, end);
            i = end;
        }
        return sb.toString();
    }
}
