package by.it.group510901.kostykovich.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {
    record FileSize(String path, int bytes) {}

    @FunctionalInterface
    interface SourceConsumer {
        void accept(String path, String text);
    }

    public static void main(String[] args) throws IOException {
        List<FileSize> sizes = new ArrayList<>();
        scanSources((path, source) -> {
            String text = clean(source, false).trim();
            sizes.add(new FileSize(path, text.getBytes(StandardCharsets.UTF_8).length));
        });
        printSizes(sizes);
    }

    static void printSizes(List<FileSize> sizes) {
        sizes.sort(Comparator.comparingInt(FileSize::bytes).thenComparing(FileSize::path));
        StringBuilder output = new StringBuilder();
        for (FileSize file : sizes) {
            output.append(file.bytes()).append(' ').append(file.path()).append(System.lineSeparator());
        }
        System.out.print(output);
    }

    static void scanSources(SourceConsumer consumer) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        try (var paths = Files.find(root, Integer.MAX_VALUE,
                (path, attributes) -> attributes.isRegularFile() && path.toString().endsWith(".java"))) {
            var files = paths.iterator();
            while (files.hasNext()) {
                Path path = files.next();
                String text;
                try {
                    text = Files.readString(path, StandardCharsets.UTF_8);
                } catch (MalformedInputException e) {
                    continue;
                }
                if (!text.contains("@" + "Test") && !text.contains("org.junit." + "Test")) {
                    consumer.accept(root.relativize(path).toString(), text);
                }
            }
        }
    }

    static String clean(String source, boolean removeComments) {
        StringBuilder result = new StringBuilder(source.length());
        boolean declaration = false;
        int index = 0;
        while (index < source.length()) {
            char current = source.charAt(index);
            int end = index + 1;
            if (current == '/' && end < source.length()
                    && (source.charAt(end) == '/' || source.charAt(end) == '*')) {
                boolean block = source.charAt(end) == '*';
                end = commentEnd(source, end + 1, block);
                if (!declaration && !removeComments) {
                    result.append(source, index, end);
                } else if (!declaration && block && result.length() > 0 && end < source.length()
                        && result.charAt(result.length() - 1) > 32 && source.charAt(end) > 32) {
                    result.append(' ');
                }
            } else if (current == '"' || current == '\'') {
                end = quotedEnd(source, index, current);
                if (!declaration) {
                    result.append(source, index, end);
                }
            } else if (Character.isJavaIdentifierStart(current)) {
                while (end < source.length() && Character.isJavaIdentifierPart(source.charAt(end))) {
                    end++;
                }
                if ((end - index == 7 && source.startsWith("package", index))
                        || (end - index == 6 && source.startsWith("import", index))) {
                    declaration = true;
                }
                if (!declaration) {
                    result.append(source, index, end);
                }
            } else if (declaration && current == ';') {
                declaration = false;
                end = skipDeclarationLine(source, end, result);
            } else if (!declaration) {
                result.append(current);
            }
            index = end;
        }
        return result.toString();
    }

    private static int commentEnd(String source, int start, boolean block) {
        if (block) {
            int closing = source.indexOf("*/", start);
            return closing < 0 ? source.length() : closing + 2;
        }
        int end = start;
        while (end < source.length() && source.charAt(end) != '\n' && source.charAt(end) != '\r') {
            end++;
        }
        return end;
    }

    private static int quotedEnd(String source, int start, char quote) {
        boolean textBlock = quote == '"' && source.startsWith("\"\"\"", start);
        int index = start + (textBlock ? 3 : 1);
        while (index < source.length()) {
            if (source.charAt(index) == '\\') {
                index += 2;
            } else if (textBlock && source.startsWith("\"\"\"", index)) {
                return index + 3;
            } else if (!textBlock && source.charAt(index) == quote) {
                return index + 1;
            } else {
                index++;
            }
        }
        return source.length();
    }

    private static int skipDeclarationLine(String source, int end, StringBuilder result) {
        int next = end;
        while (next < source.length() && isHorizontalControl(source.charAt(next))) {
            next++;
        }
        if (next < source.length() && !isLineBreak(source.charAt(next))) {
            return end;
        }
        int indentation = result.length();
        while (indentation > 0 && isHorizontalControl(result.charAt(indentation - 1))) {
            indentation--;
        }
        if (indentation > 0 && !isLineBreak(result.charAt(indentation - 1))) {
            return end;
        }
        result.setLength(indentation);
        return afterLineBreak(source, next);
    }

    private static boolean isHorizontalControl(char character) {
        return character < 33 && !isLineBreak(character);
    }

    static boolean isLineBreak(char character) {
        return character == '\n' || character == '\r';
    }

    static int afterLineBreak(String text, int index) {
        if (index == text.length()) {
            return index;
        }
        if (text.charAt(index) == '\r' && index + 1 < text.length() && text.charAt(index + 1) == '\n') {
            return index + 2;
        }
        return index + 1;
    }
}
