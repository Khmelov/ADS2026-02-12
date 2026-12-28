package by.it.group510901.cheshun.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class SourceScannerB {

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<FileInfo> results = new ArrayList<>();

        for (Path file : javaFiles) {
            String text;
            try {
                text = Files.readString(file, StandardCharsets.UTF_8);
            } catch (MalformedInputException e) {

                try {
                    byte[] bytes = Files.readAllBytes(file);
                    text = new String(bytes, StandardCharsets.ISO_8859_1);
                } catch (IOException ex) {
                    System.err.println("Не удалось прочитать файл: " + file + " — " + ex.getMessage());
                    continue;
                }
            } catch (IOException e) {
                System.err.println("Ошибка чтения файла: " + file + " — " + e.getMessage());
                continue;
            }


            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            String processed = process(text);

            // Относительный путь
            String relPath = srcPath.relativize(file).toString();
            int size = processed.getBytes(StandardCharsets.UTF_8).length;
            results.add(new FileInfo(relPath, size));
        }

        results.sort(Comparator
                .comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.path));

        for (FileInfo fi : results) {
            System.out.println(fi.size + " " + fi.path);
        }
    }

    private static String process(String text) {

        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();
        while (i < n) {
            int lineStart = i;
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;
            String line = text.substring(lineStart, lineEnd);
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {

            } else {
                sb.append(line).append('\n');
            }
            i = lineEnd + 1;
        }
        String noImports = sb.toString();

        // комментарии за O(n)
        String noComments = removeComments(noImports);


        String trimmed = stripNonPrintableEdges(noComments);

        // пустые строки
        StringBuilder result = new StringBuilder();
        for (String line : trimmed.split("\n", -1)) {
            if (!line.trim().isEmpty()) {
                result.append(line).append('\n');
            }
        }
        // убрать последний перевод строки
        if (result.length() > 0 && result.charAt(result.length() - 1) == '\n') {
            result.setLength(result.length() - 1);
        }
        return result.toString();
    }

    // удаление комментариев
    private static String removeComments(String s) {
        StringBuilder out = new StringBuilder(s.length());
        int i = 0;
        int n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '"' || c == '\'') {
                // строковый/символьный литерал — копируем целиком
                char quote = c;
                out.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    out.append(d);
                    if (d == '\\' && i + 1 < n) {
                        out.append(s.charAt(i + 1));
                        i += 2;
                        continue;
                    }
                    i++;
                    if (d == quote) break;
                }
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                // однострочный комментарий
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                // многострочный комментарий
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                if (i + 1 < n) i += 2;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static String stripNonPrintableEdges(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    private static class FileInfo {
        String path;
        int size;
        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}
