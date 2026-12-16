package by.it.group510902.konchatov.lesson15;
import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerB {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileInfo> result = new ArrayList<>();

        try {
            Files.walk(root)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String text;
                            try {
                                text = Files.readString(p);
                            } catch (MalformedInputException e) {
                                return; 
                            }

                            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                return;
                            }
                            StringBuilder sb = new StringBuilder(text.length());
                            String[] lines = text.split("\n", -1);
                            for (String line : lines) {
                                String t = line.stripLeading();
                                if (t.startsWith("package ")) continue;
                                if (t.startsWith("import ")) continue;
                                sb.append(line).append('\n');
                            }
                            String noComments = del2(sb.toString());
                            String cleaned = del1(noComments);
                            String noEmpty = del3(cleaned);

                            byte[] bytes = noEmpty.getBytes(StandardCharsets.UTF_8);
                            String relPath = root.relativize(p).toString();
                            result.add(new FileInfo(relPath, bytes.length));

                        } catch (IOException e) {
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }

        result.sort(Comparator
                .comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.path));

        for (FileInfo f : result) {
            System.out.println(f.size + " " + f.path);
        }
    }

    private static String del2(String s) {
        StringBuilder out = new StringBuilder(s.length());
        int n = s.length();
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                i = Math.min(i + 2, n);
            } else if (c == '"' || c == '\'') {
                char quote = c;
                out.append(c);
                i++;
                while (i < n) {
                    char ch = s.charAt(i);
                    out.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        out.append(s.charAt(i));
                        i++;
                    } else if (ch == quote) {
                        break;
                    }
                }
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    private static String del1(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    private static String del3(String s) {
        StringBuilder out = new StringBuilder(s.length());
        String[] lines = s.split("\n", -1);
        for (String line : lines) {
            if (line.strip().isEmpty()) continue;
            out.append(line).append('\n');
        }
        if (out.length() > 0) out.setLength(out.length() - 1);
        return out.toString();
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