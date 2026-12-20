package by.it.group551001.vinogradov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;

public class SourceScannerB {

    public static class F {
        long size;
        String s;
        Path path;

        F(Path p) throws IOException {
            s = Files.readString(p, StandardCharsets.UTF_8);
            path = p;
        }
    }

    public static final Comparator<F> comp = Comparator.comparingLong((F f) -> f.size).thenComparing(f -> f.path.toString());

    static ArrayList<F> readFiles(Path root) throws IOException {
        ArrayList<F> files = new ArrayList<>();
        if (!Files.isDirectory(root)) return files;

        try (var walk = Files.walk(root)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            F f = new F(p);
                            if (!f.s.contains("@Test") && !f.s.contains("org.junit.Test")) {
                                f.s = cleanSource(f.s);
                                f.s = removeEmptyLines(f.s);
                                f.size = f.s.getBytes(StandardCharsets.UTF_8).length;
                                f.path = root.relativize(p);
                                files.add(f);
                            }
                        } catch (IOException ignored) {
                        }
                    });
        }
        return files;
    }

    static String cleanSource(String s) {
        StringBuilder result = new StringBuilder(s.length());
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < s.length()
                    && (s.charAt(i + 1) == '/' || s.charAt(i + 1) == '*')) {
                int end = commentEnd(s, i);
                for (int j = i; j < end; j++) {
                    char next = s.charAt(j);
                    if (next == '\r' || next == '\n') result.append(next);
                }
                i = end;
            } else if (c == '"' || c == '\'') {
                int end = quotedEnd(s, i);
                result.append(s, i, end);
                i = end;
            } else if (Character.isJavaIdentifierStart(c)) {
                int end = i + 1;
                while (end < s.length() && Character.isJavaIdentifierPart(s.charAt(end))) {
                    end++;
                }
                boolean declaration = end - i == 7 && s.startsWith("package", i)
                        || end - i == 6 && s.startsWith("import", i);
                if (declaration) {
                    int indent = result.length();
                    while (indent > 0 && result.charAt(indent - 1) < 33
                            && result.charAt(indent - 1) != '\r'
                            && result.charAt(indent - 1) != '\n') {
                        indent--;
                    }
                    if (indent == 0 || result.charAt(indent - 1) == '\r'
                            || result.charAt(indent - 1) == '\n') {
                        result.setLength(indent);
                    }

                    i = declarationEnd(s, end);
                    while (i < s.length() && s.charAt(i) < 33
                            && s.charAt(i) != '\r' && s.charAt(i) != '\n') {
                        i++;
                    }
                    if (i < s.length() && s.charAt(i) == '\r') {
                        i++;
                    }
                    if (i < s.length() && s.charAt(i) == '\n') i++;
                } else {
                    result.append(s, i, end);
                    i = end;
                }
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString().trim();
    }

    private static int commentEnd(String s, int start) {
        if (s.charAt(start + 1) == '*') {
            int end = s.indexOf("*/", start + 2);
            return end < 0 ? s.length() : end + 2;
        }
        int end = start + 2;
        while (end < s.length() && s.charAt(end) != '\r' && s.charAt(end) != '\n') {
            end++;
        }
        return end;
    }

    private static int quotedEnd(String s, int start) {
        char quote = s.charAt(start);
        boolean textBlock = quote == '"' && s.startsWith("\"\"\"", start);
        int i = start + (textBlock ? 3 : 1);
        while (i < s.length()) {
            if (s.charAt(i) == '\\') {
                i = Math.min(i + 2, s.length());
            } else if (textBlock && s.startsWith("\"\"\"", i)) {
                return i + 3;
            } else if (!textBlock && s.charAt(i) == quote) {
                return i + 1;
            } else {
                i++;
            }
        }
        return s.length();
    }

    private static int declarationEnd(String s, int start) {
        int i = start;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == ';') return i + 1;
            if (c == '/' && i + 1 < s.length()
                    && (s.charAt(i + 1) == '/' || s.charAt(i + 1) == '*')) {
                i = commentEnd(s, i);
            } else if (c == '"' || c == '\'') {
                i = quotedEnd(s, i);
            } else {
                i++;
            }
        }
        return i;
    }

    private static String removeEmptyLines(String s) {
        StringBuilder result = new StringBuilder(s.length());
        int start = 0;
        while (start < s.length()) {
            int end = start;
            boolean empty = true;
            while (end < s.length() && s.charAt(end) != '\r' && s.charAt(end) != '\n') {
                if (s.charAt(end) >= 33) {
                    empty = false;
                }
                end++;
            }
            int next = end;
            if (next < s.length() && s.charAt(next) == '\r') next++;
            if (next < s.length() && s.charAt(next) == '\n') next++;
            if (!empty) result.append(s, start, next);
            start = next;
        }
        return result.toString().trim();
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir")
                + File.separator + "src" + File.separator);
        ArrayList<F> files = readFiles(root);
        files.sort(comp);
        for (F f : files) {
            System.out.println(f.size + " " + f.path);
        }
    }
}
