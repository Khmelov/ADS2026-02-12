package by.it.group551003.sologub.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    private static class FileInfo {
        long size;
        String path;

        FileInfo(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        String srcPath = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        File srcDir = new File(srcPath);

        if (!srcDir.exists() || !srcDir.isDirectory()) {
            return;
        }

        List<FileInfo> results = new ArrayList<>();
        walk(srcDir, srcDir, results);

        results.sort(new Comparator<FileInfo>() {
            @Override
            public int compare(FileInfo o1, FileInfo o2) {
                int sizeCompare = Long.compare(o1.size, o2.size);
                if (sizeCompare != 0) {
                    return sizeCompare;
                }
                return o1.path.compareTo(o2.path);
            }
        });

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.path);
        }
    }

    private static void walk(File dir, File rootDir, List<FileInfo> results) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                walk(file, rootDir, results);
            } else if (file.getName().endsWith(".java")) {
                processFile(file, rootDir, results);
            }
        }
    }

    private static void processFile(File file, File rootDir, List<FileInfo> results) {
        try {
            String content = readFileWithFallback(file);

            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                return;
            }

            String cleaned = processContent(content);

            byte[] bytes = cleaned.getBytes(StandardCharsets.UTF_8);
            String relativePath = rootDir.toPath().relativize(file.toPath()).toString();

            results.add(new FileInfo(bytes.length, relativePath));

        } catch (IOException e) {
        }
    }

    private static String readFileWithFallback(File file) throws IOException {
        try {
            return Files.readString(file.toPath(), StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            return Files.readString(file.toPath(), Charset.forName("Windows-1251"));
        }
    }

    private static String processContent(String text) {
        StringBuilder sb = new StringBuilder();
        String[] lines = text.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append("\n");
        }
        text = sb.toString();

        text = removeComments(text);

        sb = new StringBuilder();
        for (String line : text.split("\n")) {
            if (!line.trim().isEmpty()) {
                sb.append(line).append("\n");
            }
        }
        text = sb.toString();

        return text.trim();
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder();
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean escape = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    result.append(c);
                }
                continue;
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < text.length() && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i++;
                }
                continue;
            }

            if (inString) {
                result.append(c);
                if (escape) {
                    escape = false;
                } else if (c == '\\') {
                    escape = true;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }

            if (inChar) {
                result.append(c);
                if (escape) {
                    escape = false;
                } else if (c == '\\') {
                    escape = true;
                } else if (c == '\'') {
                    inChar = false;
                }
                continue;
            }

            if (c == '/' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);
                if (next == '/') {
                    inLineComment = true;
                    i++;
                    continue;
                } else if (next == '*') {
                    inBlockComment = true;
                    i++;
                    continue;
                }
            } else if (c == '"') {
                inString = true;
                result.append(c);
            } else if (c == '\'') {
                inChar = true;
                result.append(c);
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
