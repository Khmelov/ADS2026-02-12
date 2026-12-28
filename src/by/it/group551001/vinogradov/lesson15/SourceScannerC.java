package by.it.group551001.vinogradov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SourceScannerC {

    public static class F {
        String s;
        Path path;

        F(Path p) throws IOException {
            s = Files.readString(p, StandardCharsets.UTF_8);
            path = p;
        }
    }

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
                                f.path = root.relativize(p);
                                files.add(f);
                            }
                        } catch (IOException ignored) {
                            // Skip unreadable files, including malformed UTF-8.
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
                // Preserve line boundaries for whitespace normalization.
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

    private static final int MAX_EDITS = 9;

    private static class Group {
        final String s;
        final ArrayList<String> paths = new ArrayList<>();
        final ArrayList<Group> copies = new ArrayList<>();
        final ArrayList<String> matches = new ArrayList<>();

        Group(String s) {
            this.s = s;
        }
    }

    static String normalizeWhitespace(String s) {
        StringBuilder result = new StringBuilder(s.length());
        boolean space = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                space = !result.isEmpty();
            } else {
                if (space) result.append(' ');
                result.append(c);
                space = false;
            }
        }
        return result.toString();
    }

    static boolean isCopy(String first, String second) {
        int m = first.length();
        int n = second.length();
        if (Math.abs(m - n) > MAX_EDITS) return false;
        int offset = MAX_EDITS + 1;
        int[] previous = new int[2 * MAX_EDITS + 3];
        int[] current = new int[previous.length];
        Arrays.fill(previous, offset);
        for (int j = 0; j <= Math.min(n, MAX_EDITS); j++) {
            previous[j + offset] = j;
        }
        for (int i = 1; i <= m; i++) {
            Arrays.fill(current, offset);
            if (i <= MAX_EDITS) current[offset - i] = i;
            int from = Math.max(1, i - MAX_EDITS);
            int to = Math.min(n, i + MAX_EDITS);
            for (int j = from; j <= to; j++) {
                int column = j - i + offset;
                int cost = first.charAt(i - 1) == second.charAt(j - 1) ? 0 : 1;
                current[column] = Math.min(previous[column + 1] + 1,
                        Math.min(current[column - 1] + 1, previous[column] + cost));
            }
            int[] temp = previous;
            previous = current;
            current = temp;
        }
        return previous[n - m + offset] <= MAX_EDITS;
    }

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir")
                + File.separator + "src" + File.separator);
        ArrayList<F> files = readFiles(root);
        Map<String, Group> unique = new HashMap<>();
        for (F f : files) {
            f.s = normalizeWhitespace(f.s);
            Group group = unique.computeIfAbsent(f.s, Group::new);
            group.paths.add(f.path.toString());
        }

        ArrayList<Group> groups = new ArrayList<>(unique.values());
        groups.sort(Comparator.comparingInt(group -> group.s.length()));
        if (groups.isEmpty()) return;

        for (int i = 0; i < groups.size(); i++) {
            Group first = groups.get(i);
            for (int j = i + 1; j < groups.size(); j++) {
                Group second = groups.get(j);
                if (second.s.length() - first.s.length() > MAX_EDITS) break;
                if (isCopy(first.s, second.s)) {
                    first.copies.add(second);
                    second.copies.add(first);
                }
            }
        }

        for (Group group : groups) {
            group.matches.addAll(group.paths);
            for (Group copy : group.copies) group.matches.addAll(copy.paths);
            group.matches.sort(String::compareTo);
        }

        files.sort(Comparator.comparing(f -> f.path.toString()));
        for (F f : files) {
            Group group = unique.get(f.s);
            if (group.matches.size() < 2) continue;
            String path = f.path.toString();
            System.out.println(path);
            for (String copy : group.matches) {
                if (!copy.equals(path)) System.out.println("copy: " + copy);
            }
        }
    }
}
