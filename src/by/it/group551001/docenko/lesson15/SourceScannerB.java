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

public class SourceScannerB {
    private record FileSize(String path, int bytes) {}

    public static void main(String[] args) throws IOException {
        List<FileSize> files = readSizes();
        files.sort(Comparator.comparingInt(FileSize::bytes).thenComparing(FileSize::path));
        for (FileSize file : files) {
            System.out.println(file.bytes() + " " + file.path());
        }
    }

    private static List<FileSize> readSizes() throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<FileSize> files = new ArrayList<>();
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
                        String text = removeBlankLines(removeDeclarationsAndComments(source).trim());
                        int bytes = text.getBytes(StandardCharsets.UTF_8).length;
                        files.add(new FileSize(root.relativize(file).toString(), bytes));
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
                appendCommentSeparator(result, source, index, end);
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

    private static void appendCommentSeparator(StringBuilder result, String source, int start, int end) {
        boolean hasLineBreak = false;
        for (int index = start; index < end; index++) {
            char current = source.charAt(index);
            if (isLineBreak(current)) {
                result.append(current);
                hasLineBreak = true;
            }
        }
        if (!hasLineBreak && result.length() > 0 && end < source.length()
                && result.charAt(result.length() - 1) >= 33 && source.charAt(end) >= 33) {
            result.append(' ');
        }
    }

    private static String removeBlankLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            int end = start;
            boolean blank = true;
            while (end < text.length() && !isLineBreak(text.charAt(end))) {
                blank &= text.charAt(end) < 33;
                end++;
            }
            int next = afterLineBreak(text, end);
            if (!blank) {
                result.append(text, start, next);
            }
            start = next;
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
}
