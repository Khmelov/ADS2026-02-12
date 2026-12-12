package by.it.group551001.docenko.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerC {
    private static final int MAX_EDITS = 9;
    private static final int TOO_FAR = MAX_EDITS + 1;
    private static final int BUCKET_COUNT = 64;

    private record Source(String path, String text, int[] frequencies, List<String> copies) {
        private Source(String path, String text) {
            this(path, text, countCharacters(text), new ArrayList<>());
        }

        private int length() {
            return text.length();
        }
    }

    public static void main(String[] args) throws IOException {
        List<Source> files = readSources();
        files.sort(Comparator.comparingInt(Source::length));
        if (files.isEmpty()) {
            return;
        }

        int longest = files.get(files.size() - 1).length();
        int[] previous = new int[longest + 1];
        int[] current = new int[longest + 1];
        for (int first = 0; first < files.size(); first++) {
            Source left = files.get(first);
            for (int second = first + 1; second < files.size(); second++) {
                Source right = files.get(second);
                if (right.length() - left.length() > MAX_EDITS) {
                    break;
                }
                if (frequenciesMatch(left.frequencies(), right.frequencies())
                        && withinDistance(left.text(), right.text(), previous, current)) {
                    left.copies().add(right.path());
                    right.copies().add(left.path());
                }
            }
        }

        files.sort(Comparator.comparing(Source::path));
        for (Source file : files) {
            if (!file.copies().isEmpty()) {
                file.copies().sort(Comparator.naturalOrder());
                StringBuilder group = new StringBuilder(file.path()).append(System.lineSeparator());
                for (String copy : file.copies()) {
                    group.append("  ").append(copy).append(System.lineSeparator());
                }
                System.out.print(group);
            }
        }
    }

    private static List<Source> readSources() throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Source> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (file.getFileName().toString().endsWith(".java")
                        && (attributes.isRegularFile() || Files.isRegularFile(file))) {
                    String source;
                    try {
                        source = Files.readString(file, StandardCharsets.UTF_8);
                    } catch (IOException ignored) {
                        return FileVisitResult.CONTINUE;
                    }
                    if (!source.contains("@" + "Test") && !source.contains("org.junit." + "Test")) {
                        String normalized = normalizeSpaces(removeDeclarationsAndComments(source));
                        files.add(new Source(root.relativize(file).toString(), normalized));
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private static String removeDeclarationsAndComments(String source) {
        StringBuilder result = new StringBuilder(source.length());
        int copyFrom = 0;
        int index = 0;
        while (index < source.length()) {
            char current = source.charAt(index);
            if (current == '"' || current == '\'') {
                index = literalEnd(source, index);
            } else if (isComment(source, index)) {
                int end = commentEnd(source, index);
                result.append(source, copyFrom, index);
                if (result.length() > 0 && end < source.length()
                        && result.charAt(result.length() - 1) >= 33 && source.charAt(end) >= 33) {
                    result.append(' ');
                }
                copyFrom = end;
                index = end;
            } else if (Character.isJavaIdentifierStart(source.codePointAt(index))) {
                int start = index;
                do {
                    index += Character.charCount(source.codePointAt(index));
                } while (index < source.length() && Character.isJavaIdentifierPart(source.codePointAt(index)));
                if (isDeclaration(source, start, index)) {
                    index = declarationEnd(source, index);
                    int lineStart = start;
                    while (lineStart > copyFrom && isHorizontalSpace(source.charAt(lineStart - 1))) {
                        lineStart--;
                    }
                    int lineEnd = index;
                    while (lineEnd < source.length() && isHorizontalSpace(source.charAt(lineEnd))) {
                        lineEnd++;
                    }
                    if ((lineStart == 0 || isLineBreak(source.charAt(lineStart - 1)))
                            && (lineEnd == source.length() || isLineBreak(source.charAt(lineEnd)))) {
                        start = lineStart;
                        index = afterLineBreak(source, lineEnd);
                    }
                    result.append(source, copyFrom, start);
                    copyFrom = index;
                }
            } else {
                index++;
            }
        }
        return result.append(source, copyFrom, source.length()).toString();
    }

    private static boolean isDeclaration(String source, int start, int end) {
        int length = end - start;
        return (length == 7 && source.startsWith("package", start))
                || (length == 6 && source.startsWith("import", start));
    }

    private static int declarationEnd(String source, int index) {
        while (index < source.length() && source.charAt(index) != ';') {
            index = isComment(source, index) ? commentEnd(source, index) : index + 1;
        }
        return Math.min(index + 1, source.length());
    }

    private static int literalEnd(String source, int start) {
        char quote = source.charAt(start);
        boolean textBlock = quote == '"' && source.startsWith("\"\"\"", start);
        int index = start + (textBlock ? 3 : 1);
        while (index < source.length()) {
            char current = source.charAt(index);
            if (current == '\\') {
                index += 2;
            } else if (current == quote && (!textBlock || source.startsWith("\"\"\"", index))) {
                return index + (textBlock ? 3 : 1);
            } else {
                index++;
            }
        }
        return source.length();
    }

    private static boolean isComment(String source, int index) {
        return source.charAt(index) == '/' && index + 1 < source.length()
                && (source.charAt(index + 1) == '/' || source.charAt(index + 1) == '*');
    }

    private static int commentEnd(String source, int start) {
        int index = start + 2;
        if (source.charAt(start + 1) == '/') {
            while (index < source.length() && !isLineBreak(source.charAt(index))) {
                index++;
            }
            return index;
        }
        int close = source.indexOf("*/", index);
        return close < 0 ? source.length() : close + 2;
    }

    private static String normalizeSpaces(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean afterWhitespace = false;
        for (int index = 0; index < text.length(); index++) {
            char current = text.charAt(index);
            if (current < 33) {
                afterWhitespace = true;
            } else {
                if (afterWhitespace && result.length() > 0) {
                    result.append(' ');
                }
                result.append(current);
                afterWhitespace = false;
            }
        }
        return result.toString();
    }

    private static boolean isHorizontalSpace(char current) {
        return current < 33 && !isLineBreak(current);
    }

    private static boolean isLineBreak(char current) {
        return current == '\r' || current == '\n';
    }

    private static int afterLineBreak(String text, int index) {
        if (index == text.length()) {
            return index;
        }
        if (text.charAt(index) == '\r' && index + 1 < text.length() && text.charAt(index + 1) == '\n') {
            return index + 2;
        }
        return index + 1;
    }

    private static int[] countCharacters(String text) {
        int[] frequencies = new int[BUCKET_COUNT];
        for (int index = 0; index < text.length(); index++) {
            frequencies[text.charAt(index) % BUCKET_COUNT]++;
        }
        return frequencies;
    }

    private static boolean frequenciesMatch(int[] left, int[] right) {
        int difference = 0;
        for (int bucket = 0; bucket < BUCKET_COUNT; bucket++) {
            difference += Math.abs(left[bucket] - right[bucket]);
            if (difference > 2 * MAX_EDITS) {
                return false;
            }
        }
        return true;
    }

    private static boolean withinDistance(String left, String right, int[] previous, int[] current) {
        int start = 0;
        int leftEnd = left.length();
        int rightEnd = right.length();
        while (start < leftEnd && left.charAt(start) == right.charAt(start)) {
            start++;
        }
        while (leftEnd > start && left.charAt(leftEnd - 1) == right.charAt(rightEnd - 1)) {
            leftEnd--;
            rightEnd--;
        }
        int rows = leftEnd - start;
        int columns = rightEnd - start;
        if (rows == 0) {
            return columns <= MAX_EDITS;
        }

        int initialEnd = Math.min(columns, MAX_EDITS);
        for (int column = 0; column <= initialEnd; column++) {
            previous[column] = column;
        }
        if (initialEnd < columns) {
            previous[initialEnd + 1] = TOO_FAR;
        }

        for (int row = 1; row <= rows; row++) {
            int low = Math.max(1, row - MAX_EDITS);
            int high = Math.min(columns, row + MAX_EDITS);
            current[low - 1] = row <= MAX_EDITS ? row : TOO_FAR;
            int minimum = current[low - 1];
            char character = left.charAt(start + row - 1);
            for (int column = low; column <= high; column++) {
                int substitution = previous[column - 1]
                        + (character == right.charAt(start + column - 1) ? 0 : 1);
                current[column] = Math.min(substitution, 1 + Math.min(previous[column], current[column - 1]));
                minimum = Math.min(minimum, current[column]);
            }
            if (minimum > MAX_EDITS) {
                return false;
            }
            if (high < columns) {
                current[high + 1] = TOO_FAR;
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[columns] <= MAX_EDITS;
    }
}
