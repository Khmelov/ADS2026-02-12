package by.it.group551001.bochilo.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

final class SourceFiles {
    private static final Pattern DIRECTIVE = Pattern.compile(
            "[ \\t\\f]*+(?:package|import)\\b[^\\r\\n]*+");
    private static final Pattern EMPTY_LINE = Pattern.compile("(?m)^[ \\t\\f]*+(?:\\r\\n|\\n|\\r)");
    private static final Pattern WHITESPACE = Pattern.compile("[\\x00-\\x20]++");

    record Source(String path, String text) {}
    private record FileSize(String path, int bytes) {}

    private SourceFiles() {}

    static List<Source> read(boolean removeComments) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Source> sources = new ArrayList<>();
        try (var paths = Files.walk(root)) {
            var javaFiles = paths.filter(path -> path.toString().endsWith(".java"))
                    .filter(Files::isRegularFile).iterator();
            while (javaFiles.hasNext()) {
                Path path = javaFiles.next();
                String text;
                try {
                    text = Files.readString(path, StandardCharsets.UTF_8);
                } catch (IOException ignored) {
                    continue;
                }
                if (!text.contains("@" + "Test") && !text.contains("org.junit." + "Test")) {
                    sources.add(new Source(root.relativize(path).toString(), clean(text, removeComments)));
                }
            }
        }
        return sources;
    }

    static void printSizes(boolean removeComments) throws IOException {
        read(removeComments).stream()
                .map(source -> {
                    String text = source.text();
                    if (removeComments) {
                        text = EMPTY_LINE.matcher(text).replaceAll("");
                    }
                    return new FileSize(source.path(), text.getBytes(StandardCharsets.UTF_8).length);
                })
                .sorted(Comparator.comparingInt(FileSize::bytes).thenComparing(FileSize::path))
                .forEach(file -> System.out.println(file.bytes() + " " + file.path()));
    }

    static String normalize(String text) {
        return WHITESPACE.matcher(text).replaceAll(" ");
    }

    private static String clean(String text, boolean removeComments) {
        StringBuilder result = new StringBuilder(text.length());
        var directive = DIRECTIVE.matcher(text);
        int i = 0;
        while (i < text.length()) {
            if ((i == 0 || text.charAt(i - 1) == '\n' || text.charAt(i - 1) == '\r')
                    && directive.region(i, text.length()).lookingAt()) {
                i = directive.end();
                if (i < text.length() && text.charAt(i) == '\r') {
                    i++;
                }
                if (i < text.length() && text.charAt(i) == '\n') {
                    i++;
                }
                continue;
            }

            char current = text.charAt(i);
            if (current == '"' || current == '\'') {
                int end = literalEnd(text, i);
                result.append(text, i, end);
                i = end;
            } else if (text.startsWith("//", i)) {
                int end = i + 2;
                while (end < text.length() && text.charAt(end) != '\n' && text.charAt(end) != '\r') {
                    end++;
                }
                if (!removeComments) {
                    result.append(text, i, end);
                }
                i = end;
            } else if (text.startsWith("/*", i)) {
                int close = text.indexOf("*/", i + 2);
                int end = close < 0 ? text.length() : close + 2;
                if (!removeComments) {
                    result.append(text, i, end);
                }
                i = end;
            } else {
                result.append(current);
                i++;
            }
        }
        int start = 0;
        int end = result.length();
        while (start < end && result.charAt(start) < 33) {
            start++;
        }
        while (end > start && result.charAt(end - 1) < 33) {
            end--;
        }
        return result.substring(start, end);
    }

    private static int literalEnd(String text, int start) {
        String delimiter = text.startsWith("\"\"\"", start) ? "\"\"\"" : text.substring(start, start + 1);
        int i = start + delimiter.length();
        while (i < text.length()) {
            if (text.startsWith(delimiter, i)) {
                return i + delimiter.length();
            }
            if (text.charAt(i) == '\\' && i + 1 < text.length()) {
                i++;
            }
            i++;
        }
        return i;
    }
}
