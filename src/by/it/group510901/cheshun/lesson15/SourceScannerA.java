package by.it.group510901.cheshun.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<Result> results = new ArrayList<>();

        try (var walk = Files.walk(srcPath)) {
            walk.forEach(p -> {
                if (!p.toString().endsWith(".java")) return;
                try {
                    String text = Files.readString(p);
                    if (text.contains("@Test") || text.contains("org.junit.Test")) return;

                    String processed = process(text);
                    int size = processed.getBytes(StandardCharsets.UTF_8).length;
                    String rel = srcPath.relativize(p).toString();
                    results.add(new Result(rel, size));
                } catch (MalformedInputException e) {

                } catch (IOException e) {

                }
            });
        }

        results.sort(Comparator.comparingInt((Result r) -> r.size)
                .thenComparing(r -> r.path));

        for (Result r : results) {
            System.out.println(r.size + " " + r.path);
        }
    }

    private static String process(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineStart = i, lineEnd = i;
            while (lineEnd < n && text.charAt(lineEnd) != '\n' && text.charAt(lineEnd) != '\r') {
                lineEnd++;
            }
            String line = text.substring(lineStart, lineEnd).trim();
            if (!line.startsWith("package ") && !line.startsWith("import ")) {
                sb.append(text, lineStart, lineEnd);
            }
            if (lineEnd < n) {
                int nl = lineEnd;
                if (text.charAt(nl) == '\r' && nl + 1 < n && text.charAt(nl + 1) == '\n') {
                    nl++;
                }
                sb.append(text, lineEnd, nl + 1);
                i = nl + 1;
            } else {
                i = lineEnd;
            }
        }

        String result = sb.toString();
        int start = 0, end = result.length();
        while (start < end && result.charAt(start) < 33) start++;
        while (end > start && result.charAt(end - 1) < 33) end--;
        return result.substring(start, end);
    }

    private static class Result {
        String path;
        int size;

        Result(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}