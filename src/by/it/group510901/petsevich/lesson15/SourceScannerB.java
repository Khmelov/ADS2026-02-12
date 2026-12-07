package by.it.group510901.petsevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class SourceScannerB {
    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);
        List<FileInfo> results = new ArrayList<>();

        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString();
                if (!fileName.endsWith(".java")) {
                    return FileVisitResult.CONTINUE;
                }

                String text;
                try {
                    byte[] bytes = Files.readAllBytes(file);
                    // битые байты заменяются на U+FFFD
                    text = new String(bytes, StandardCharsets.UTF_8);
                } catch (IOException e) {
                    return FileVisitResult.CONTINUE;
                }

                // Файлы-тесты НЕ участвуют в обработке
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    return FileVisitResult.CONTINUE;
                }

                String processed = processText(text);
                int size = processed.getBytes(StandardCharsets.UTF_8).length;

                String relPath = srcPath.relativize(file).toString();
                results.add(new FileInfo(relPath, size));

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        results.sort((a, b) -> {
            if (a.size != b.size)
                return Integer.compare(a.size, b.size);
            return a.path.compareTo(b.path);
        });

        for (FileInfo fi : results)
            System.out.println(fi.size + " " + fi.path);
    }

    private static String processText(String text) {
        String s = removePackageAndImports(text);
        s = removeComments(s);
        s = trimControlChars(s);
        return removeEmptyLines(s);
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int end = lineEnd(text, i);
            String line = text.substring(i, end);
            String stripped = line.stripLeading();
            boolean skip = stripped.startsWith("package ") || stripped.startsWith("import ");
            if (!skip) {
                sb.append(line);
                if (end < n) sb.append('\n');
            }
            i = nextLine(text, end);
        }
        return sb.toString();
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            // Литерал "..." или '...' — копируем целиком
            if (c == '"' || c == '\'') {
                i = copyLiteral(text, i, c, sb);
                continue;
            }

            if (c == '/' && next == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
                    i++;
                continue;
            }

            if (c == '/' && next == '*') {
                i += 2;
                while (i < n - 1) {
                    if (text.charAt(i) == '*' && text.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
                if (i >= n - 1)
                    i = n;
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    private static String trimControlChars(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33)
            start++;
        while (end > start && text.charAt(end - 1) < 33)
            end--;
        return text.substring(start, end);
    }

    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        boolean first = true;
        while (i < n) {
            int end = lineEnd(text, i);
            boolean empty = true;
            for (int k = i; k < end; k++) {
                if (text.charAt(k) > 32) { empty = false; break; }
            }
            if (!empty) {
                if (!first) sb.append('\n');
                sb.append(text, i, end);
                first = false;
            }
            i = nextLine(text, end);
        }
        return sb.toString();
    }

    private static int lineEnd(String text, int from) {
        int n = text.length();
        int i = from;
        while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r')
            i++;
        return i;
    }

    private static int nextLine(String text, int end) {
        int n = text.length();
        if (end >= n) return n;
        if (text.charAt(end) == '\r') {
            int i = end + 1;
            if (i < n && text.charAt(i) == '\n') i++;
            return i;
        }
        return end + 1;
    }

    private static int copyLiteral(String text, int i, char quote, StringBuilder sb) {
        int n = text.length();
        sb.append(text.charAt(i));
        i++;
        while (i < n) {
            char ch = text.charAt(i);
            sb.append(ch);
            i++;
            if (ch == '\\' && i < n) {
                sb.append(text.charAt(i));
                i++;
            } else if (ch == quote) break;
        }
        return i;
    }

    private static class FileInfo {
        final String path;
        final int size;

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}