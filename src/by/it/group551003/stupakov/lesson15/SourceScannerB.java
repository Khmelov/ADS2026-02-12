package by.it.group551003.stupakov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerB {

    private static final CodingErrorAction ACTION = CodingErrorAction.REPLACE;

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        Map<String, Integer> sizes = new HashMap<>();

        for (Path file : listJavaFiles(root)) {
            String text = readText(file);
            if (text == null || isTest(text)) continue;

            text = process(text);
            sizes.put(root.relativize(file).toString(),
                    text.getBytes(StandardCharsets.UTF_8).length);
        }

        List<String> names = new ArrayList<>(sizes.keySet());
        names.sort((a, b) -> {
            int c = Integer.compare(sizes.get(a), sizes.get(b));
            return c != 0 ? c : a.compareTo(b);
        });

        for (String name : names)
            System.out.println(sizes.get(name) + " " + name);
    }

    private static List<Path> listJavaFiles(Path root) throws IOException {
        try (Stream<Path> stream = Files.walk(root)) {
            return stream.filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }
    }

    private static String readText(Path file) {
        try {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(ACTION)
                    .onUnmappableCharacter(ACTION);
            return decoder.decode(ByteBuffer.wrap(Files.readAllBytes(file))).toString();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static boolean isTest(String text) {
        return text.contains("@Test") || text.contains("org.junit.Test");
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            end = (end < 0) ? n : end + 1;
            int s = pos;
            while (s < end && text.charAt(s) < 33) s++;
            if (!text.startsWith("package ", s) && !text.startsWith("import ", s))
                sb.append(text, pos, end);
            pos = end;
        }
        return sb.toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            if (c == '"' || c == '\'') {
                String q = text.startsWith("\"\"\"", i) ? "\"\"\"" : String.valueOf(c);
                int j = i + q.length();
                while (j < n && !text.startsWith(q, j)) {
                    if (text.charAt(j) == '\\') j++;
                    j++;
                }
                j = Math.min(j + q.length(), n);
                sb.append(text, i, j);
                i = j;
            } else if (text.startsWith("//", i)) {
                while (i < n && text.charAt(i) != '\n') i++;
            } else if (text.startsWith("/*", i)) {
                int end = text.indexOf("*/", i + 2);
                i = (end < 0) ? n : end + 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static String process(String text) {
        text = removePackageAndImports(text);
        text = removeComments(text);
        text = trimLow(text);
        text = removeEmptyLines(text);
        return text;
    }

    private static String trimLow(String s) {
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            end = (end < 0) ? n : end + 1;
            boolean empty = true;
            for (int k = pos; k < end && empty; k++) empty = text.charAt(k) < 33;
            if (!empty) sb.append(text, pos, end);
            pos = end;
        }
        return sb.toString();
    }
}