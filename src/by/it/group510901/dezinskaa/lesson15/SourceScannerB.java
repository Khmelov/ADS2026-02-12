package by.it.group510901.dezinskaa.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerB {

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath)) return;

        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.toString().contains(File.separator + "out" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + "build" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + "target" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + ".git" + File.separator))
                    .collect(Collectors.toList());
        }

        List<Result> results = javaFiles.parallelStream()
                .map(p -> processFile(p, srcPath))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        results.sort((a, b) -> { // растав по озр размер один разм раств по путям
            int cmp = Long.compare(a.size, b.size);
            if (cmp != 0) return cmp;
            return a.path.compareTo(b.path);
        });

        for (Result r : results) {
            System.out.println(r.size + " " + r.path);
        }
    }

    static class Result {//разм и путь
        long size;
        String path;
        Result(long size, String path) { this.size = size; this.path = path; }
    }

    private static Result processFile(Path p, Path srcPath) {
        try {
            byte[] bytes = Files.readAllBytes(p);
            String text = new String(bytes, StandardCharsets.UTF_8);

            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }

            text = removePackageAndImports(text);
            text = removeComments(text);
            text = trimWhitespace(text);
            text = removeEmptyLinesFast(text);

            byte[] outBytes = text.getBytes(StandardCharsets.UTF_8);
            String rel = srcPath.relativize(p).toString();

            return new Result(outBytes.length, rel);
        } catch (Exception e) {
            return null;
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder();
        int i = 0, n = text.length();
        while (i < n) {
            int lineStart = i;
            boolean atStart = (lineStart == 0) || text.charAt(lineStart - 1) == '\n';
            if (atStart) {
                int lineEnd = text.indexOf('\n', lineStart);
                if (lineEnd == -1) lineEnd = n;
                String line = text.substring(lineStart, lineEnd).strip();
                if (line.startsWith("package ") || line.startsWith("import ")) {
                    i = (lineEnd < n) ? lineEnd + 1 : n;
                    continue;
                }
            }
            sb.append(text.charAt(i));
            i++;
        }
        return sb.toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder();
        int n = text.length();
        boolean inString = false, inChar = false, escaped = false;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (escaped) { sb.append(c); escaped = false; continue; }
            if (c == '\\' && (inString || inChar)) { sb.append(c); escaped = true; continue; }
            if (c == '"' && !inChar) { inString = !inString; sb.append(c); continue; }
            if (c == '\'' && !inString) { inChar = !inChar; sb.append(c); continue; }

            if (!inString && !inChar) {
                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                    i++; continue;
                }
                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                    i += 2;
                    while (i < n && text.charAt(i) != '\n') i++;
                    if (i < n) sb.append('\n');
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static String trimWhitespace(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }


    private static String removeEmptyLinesFast(String text) { // удален пустых строк без split
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n') i++;
            int lineEnd = i;
            // провер, есть ли в строке непробел символ
            boolean hasContent = false;
            for (int j = lineStart; j < lineEnd; j++) {
                if (text.charAt(j) > 32) { hasContent = true; break; }
            }
            if (hasContent) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(text, lineStart, lineEnd);
            }
            if (i < n) i++; // пропускаем \n
        }
        return sb.toString();
    }
}