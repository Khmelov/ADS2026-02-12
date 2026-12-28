package by.it.group510902.ryzhkov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerB {

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Map.Entry<Long, String>> result = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                String text = readSafe(p);
                if (text == null)
                    return;
                if (text.contains("@Test") || text.contains("org.junit.Test"))
                    return;
                String cleaned = process(text);
                long size = cleaned.getBytes(StandardCharsets.UTF_8).length;
                result.add(Map.entry(size, root.relativize(p).toString()));
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        result.sort(Comparator
                .comparingLong((Map.Entry<Long, String> e) -> e.getKey())
                .thenComparing(Map.Entry::getValue));

        for (Map.Entry<Long, String> e : result) {
            System.out.println(e.getKey() + " " + e.getValue());
        }
    }

    static String readSafe(Path p) {
        try {
            return Files.readString(p, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            return null;
        } catch (IOException e) {
            return null;
        }
    }

    static String process(String text) {
        String s = removePackageAndImports(text);
        s = removeComments(s);
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) < 33)
            start++;
        while (end > start && s.charAt(end - 1) < 33)
            end--;
        s = s.substring(start, end);
        return removeEmptyLines(s);
    }

    static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
                i++;
            String line = text.substring(lineStart, i);
            int termStart = i;
            while (i < n && (text.charAt(i) == '\n' || text.charAt(i) == '\r'))
                i++;
            String t = line.trim();
            if (!t.startsWith("package ") && !t.startsWith("import ")) {
                sb.append(line);
                sb.append(text, termStart, i);
            }
        }
        return sb.toString();
    }

    static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
                    i++;
                continue;
            }
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/'))
                    i++;
                i = Math.min(i + 2, n);
                continue;
            }
            if (c == '"' || c == '\'') {
                char quote = c;
                sb.append(c);
                i++;
                while (i < n) {
                    char d = text.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (d == quote) {
                        break;
                    }
                }
                continue;
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder();
        int i = 0, n = text.length();
        while (i < n) {
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
                i++;
            String line = text.substring(lineStart, i);
            while (i < n && (text.charAt(i) == '\n' || text.charAt(i) == '\r'))
                i++;

            if (!line.trim().isEmpty()) {
                if (sb.length() > 0)
                    sb.append('\n');
                sb.append(line);
            }
        }
        return sb.toString();
    }
}