package by.it.group551003.sologub.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SourceScannerC {

    private static class FileInfo {
        String path;
        String text;

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) {
        String srcPath = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        File srcDir = new File(srcPath);

        if (!srcDir.exists() || !srcDir.isDirectory()) {
            return;
        }

        List<FileInfo> files = new ArrayList<>();
        walk(srcDir, srcDir, files);

        boolean[] printed = new boolean[files.size()];

        for (int i = 0; i < files.size(); i++) {
            if (printed[i]) continue;

            List<String> copies = new ArrayList<>();
            String basePath = files.get(i).path;
            String baseText = files.get(i).text;

            for (int j = 0; j < files.size(); j++) {
                if (i == j) continue;

                String otherPath = files.get(j).path;
                String otherText = files.get(j).text;

                if (Math.abs(baseText.length() - otherText.length()) >= 10) {
                    continue;
                }

                int dist = levenshteinDistance(baseText, otherText, 10);
                if (dist < 10) {
                    copies.add(otherPath);
                    printed[j] = true;
                }
            }

            if (!copies.isEmpty()) {
                copies.sort(String::compareTo);
                printed[i] = true;
                System.out.println(basePath);
                for (String copy : copies) {
                    System.out.println(copy);
                }
            }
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
            String relativePath = rootDir.toPath().relativize(file.toPath()).toString();

            results.add(new FileInfo(relativePath, cleaned));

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

        StringBuilder normalized = new StringBuilder();
        boolean lastWasSpace = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!lastWasSpace) {
                    normalized.append(' ');
                    lastWasSpace = true;
                }
            } else {
                normalized.append(c);
                lastWasSpace = false;
            }
        }

        return normalized.toString().trim();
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

    private static int levenshteinDistance(String a, String b, int maxDist) {
        int n = a.length();
        int m = b.length();

        if (Math.abs(n - m) >= maxDist) {
            return maxDist;
        }

        int[] prev = new int[m + 1];
        int[] curr = new int[m + 1];

        for (int j = 0; j <= m; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= n; i++) {
            curr[0] = i;
            int minRow = curr[0];

            for (int j = 1; j <= m; j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                curr[j] = Math.min(
                        Math.min(curr[j - 1] + 1, prev[j] + 1),
                        prev[j - 1] + cost
                );
                if (curr[j] < minRow) {
                    minRow = curr[j];
                }
            }

            if (minRow >= maxDist) {
                return maxDist;
            }

            int[] temp = prev;
            prev = curr;
            curr = temp;
        }

        return prev[m];
    }
}