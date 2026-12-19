package by.it.group551001.bolbas.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        File srcDir = new File(src);

        List<long[]> sizesList = new ArrayList<>();
        List<String> pathsList = new ArrayList<>();

        collectFiles(srcDir, src, sizesList, pathsList);

        int n = sizesList.size();
        Integer[] indices = new Integer[n];
        for (int i = 0; i < n; i++) indices[i] = i;

        Arrays.sort(indices, (a, b) -> {
            long sa = sizesList.get(a)[0];
            long sb = sizesList.get(b)[0];
            if (sa != sb) return Long.compare(sa, sb);
            return pathsList.get(a).compareTo(pathsList.get(b));
        });

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            int idx = indices[i];
            sb.append(sizesList.get(idx)[0])
                    .append(" ")
                    .append(pathsList.get(idx))
                    .append("\n");
        }
        System.out.print(sb);
    }

    static void collectFiles(File dir, String srcPrefix,
                             List<long[]> sizesList, List<String> pathsList) {
        File[] files = dir.listFiles();
        if (files == null) return;

        Arrays.sort(files, Comparator.comparing(File::getName));

        for (File f : files) {
            if (f.isDirectory()) {
                collectFiles(f, srcPrefix, sizesList, pathsList);
            } else if (f.getName().endsWith(".java")) {
                String text = readFileIgnoringErrors(f);
                if (text == null) continue;

                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    continue;
                }

                String processed = processText(text);
                long sizeBytes = processed.getBytes(StandardCharsets.UTF_8).length;

                // Без replace — оставляем системный разделитель
                String relPath = f.getAbsolutePath().substring(srcPrefix.length());

                sizesList.add(new long[]{sizeBytes});
                pathsList.add(relPath);
            }
        }
    }

    static String readFileIgnoringErrors(File file) {
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return null;
        }
    }

    static String processText(String text) {
        String withoutComments = removePackageImportsAndComments(text);
        String withoutEmptyLines = removeEmptyLines(withoutComments);
        return trimNonPrintable(withoutEmptyLines);
    }

    static String removePackageImportsAndComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        while (i < n) {
            int lineStart = i;
            int j = i;
            while (j < n && (text.charAt(j) == ' ' || text.charAt(j) == '\t')) j++;

            if (startsWithKeyword(text, j, n, "package ") ||
                    startsWithKeyword(text, j, n, "import ")) {
                while (i < n && text.charAt(i) != '\n') i++;
                if (i < n) i++;
                continue;
            }

            i = lineStart;
            while (i < n && text.charAt(i) != '\n') {
                char c = text.charAt(i);

                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                    while (i < n && text.charAt(i) != '\n') i++;
                    break;
                }

                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                    if (i + 1 < n) i += 2;
                    continue;
                }

                if (c == '\'') {
                    sb.append(c);
                    i++;
                    while (i < n && text.charAt(i) != '\'') {
                        if (text.charAt(i) == '\\' && i + 1 < n) {
                            sb.append(text.charAt(i));
                            i++;
                        }
                        sb.append(text.charAt(i));
                        i++;
                    }
                    if (i < n) { sb.append(text.charAt(i)); i++; }
                    continue;
                }

                if (c == '"') {
                    sb.append(c);
                    i++;
                    while (i < n && text.charAt(i) != '"') {
                        if (text.charAt(i) == '\\' && i + 1 < n) {
                            sb.append(text.charAt(i));
                            i++;
                        }
                        sb.append(text.charAt(i));
                        i++;
                    }
                    if (i < n) { sb.append(text.charAt(i)); i++; }
                    continue;
                }

                sb.append(c);
                i++;
            }

            if (i < n) {
                sb.append('\n');
                i++;
            }
        }

        return sb.toString();
    }

    static boolean startsWithKeyword(String text, int pos, int n, String keyword) {
        if (pos + keyword.length() > n) return false;
        for (int k = 0; k < keyword.length(); k++) {
            if (text.charAt(pos + k) != keyword.charAt(k)) return false;
        }
        int after = pos + keyword.length();
        if (after < n) {
            char c = text.charAt(after);
            if (Character.isLetterOrDigit(c) || c == '_') return false;
        }
        return true;
    }

    static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        while (i < n) {
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n') i++;
            int lineEnd = i;

            boolean isEmpty = true;
            for (int k = lineStart; k < lineEnd; k++) {
                if (text.charAt(k) > 32) { isEmpty = false; break; }
            }

            if (!isEmpty) {
                sb.append(text, lineStart, lineEnd);
                sb.append('\n');
            }

            if (i < n) i++;
        }

        return sb.toString();
    }

    static String trimNonPrintable(String text) {
        int start = 0, end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }
}
