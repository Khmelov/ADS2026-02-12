package by.it.group510901.parkhomenko.lesson15;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

final class JavaSources {
    record Source(String path, String text) { }

    private record FileSize(String path, int bytes) { }

    private JavaSources() { }

    static List<Source> read(boolean removeComments) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> files;
        try (var paths = Files.find(root, Integer.MAX_VALUE,
                (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".java"))) {
            files = paths.toList();
        }
        try {
            return files.parallelStream()
                    .map(path -> readSource(root, path, removeComments))
                    .filter(Objects::nonNull)
                    .toList();
        } catch (UncheckedIOException error) {
            throw error.getCause();
        }
    }

    private static Source readSource(Path root, Path path, boolean removeComments) {
        try {
            String text = Files.readString(path, StandardCharsets.UTF_8);
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }
            return new Source(root.relativize(path).toString(), strip(text, removeComments));
        } catch (MalformedInputException ignored) {
            return null;
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    static void printSizes(boolean removeComments, boolean removeBlankLines) throws IOException {
        List<FileSize> files = new ArrayList<>();
        for (Source source : read(removeComments)) {
            String text = removeBlankLines ? withoutBlankLines(source.text()) : source.text();
            int bytes = text.trim().getBytes(StandardCharsets.UTF_8).length;
            files.add(new FileSize(source.path(), bytes));
        }
        files.sort(Comparator.comparingInt(FileSize::bytes).thenComparing(FileSize::path));
        StringBuilder output = new StringBuilder();
        for (FileSize file : files) {
            output.append(file.bytes()).append(' ').append(file.path()).append('\n');
        }
        System.out.print(output);
    }

    private static String strip(String text, boolean removeComments) {
        StringBuilder output = new StringBuilder(text.length());
        boolean declaration = false;
        int index = text.startsWith("\uFEFF") ? 1 : 0;
        while (index < text.length()) {
            char current = text.charAt(index);
            int end = index + 1;
            boolean keep = !declaration;
            if (text.startsWith("//", index)) {
                while (end < text.length() && text.charAt(end) != '\n' && text.charAt(end) != '\r') {
                    end++;
                }
                keep &= !removeComments;
            } else if (text.startsWith("/*", index)) {
                int close = text.indexOf("*/", index + 2);
                end = close < 0 ? text.length() : close + 2;
                keep &= !removeComments;
            } else if (current == '"' || current == '\'') {
                end = quotedEnd(text, index);
            } else if (declaration && current == ';') {
                declaration = false;
                end = afterDeclaration(text, end);
            } else if (Character.isJavaIdentifierStart(current)) {
                while (end < text.length() && Character.isJavaIdentifierPart(text.charAt(end))) {
                    end++;
                }
                int length = end - index;
                if ((length == 7 && text.startsWith("package", index))
                        || (length == 6 && text.startsWith("import", index))) {
                    int start = output.length();
                    while (start > 0 && horizontalSpace(output.charAt(start - 1))) {
                        start--;
                    }
                    if (start == 0 || output.charAt(start - 1) == '\n' || output.charAt(start - 1) == '\r') {
                        output.setLength(start);
                    }
                    declaration = true;
                    keep = false;
                }
            }
            if (keep) {
                output.append(text, index, end);
            }
            index = end;
        }
        return output.toString();
    }

    private static int quotedEnd(String text, int start) {
        char quote = text.charAt(start);
        boolean textBlock = quote == '"' && text.startsWith("\"\"\"", start);
        int index = start + (textBlock ? 3 : 1);
        while (index < text.length()) {
            char current = text.charAt(index);
            if (current == '\\') {
                index += 2;
            } else if (textBlock ? text.startsWith("\"\"\"", index) : current == quote) {
                return index + (textBlock ? 3 : 1);
            } else {
                index++;
            }
        }
        return text.length();
    }

    private static boolean horizontalSpace(char character) {
        return character == ' ' || character == '\t' || character == '\f';
    }

    private static int afterDeclaration(String text, int start) {
        int index = start;
        while (index < text.length() && horizontalSpace(text.charAt(index))) {
            index++;
        }
        if (index < text.length() && text.charAt(index) == '\r') {
            index++;
            return index < text.length() && text.charAt(index) == '\n' ? index + 1 : index;
        }
        if (index < text.length() && text.charAt(index) == '\n') {
            return index + 1;
        }
        return start;
    }

    private static String withoutBlankLines(String text) {
        StringBuilder output = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            int end = start;
            boolean blank = true;
            while (end < text.length() && text.charAt(end) != '\r' && text.charAt(end) != '\n') {
                blank &= Character.isWhitespace(text.charAt(end));
                end++;
            }
            if (end < text.length() && text.charAt(end) == '\r') {
                end++;
            }
            if (end < text.length() && text.charAt(end) == '\n') {
                end++;
            }
            if (!blank) {
                output.append(text, start, end);
            }
            start = end;
        }
        return output.toString();
    }

    static String normalizeSpaces(String text) {
        StringBuilder output = new StringBuilder(text.length());
        boolean space = false;
        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character < 33) {
                space = !output.isEmpty();
            } else {
                if (space) {
                    output.append(' ');
                    space = false;
                }
                output.append(character);
            }
        }
        return output.toString();
    }
}
