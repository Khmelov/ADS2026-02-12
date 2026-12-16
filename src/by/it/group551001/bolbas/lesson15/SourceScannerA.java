package by.it.group551001.bolbas.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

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
            try {
                byte[] bytes = Files.readAllBytes(file.toPath());
                return new String(bytes, "windows-1251");
            } catch (IOException ex) {
                return null;
            }
        }
    }

    static String processText(String text) {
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
            while (i < n) {
                char c = text.charAt(i);
                sb.append(c);
                i++;
                if (c == '\n') break;
            }
        }

        String result = sb.toString();
        int start = 0, end = result.length();
        while (start < end && result.charAt(start) < 33) start++;
        while (end > start && result.charAt(end - 1) < 33) end--;
        return result.substring(start, end);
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
}