package by.it.group510901.kachur.lesson01.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    private record FileEntry(int byteSize, String relativePath) {
    }

    private enum State {
        NORMAL,
        IN_STRING,
        IN_CHAR,
        LINE_COMMENT,
        BLOCK_COMMENT
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src).toAbsolutePath().normalize();

        if (!Files.isDirectory(srcPath)) {
            return;
        }

        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);

        List<FileEntry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .forEach(p -> collectEntry(p, srcPath, decoder, entries));
        } catch (IOException ignored) {
        }

        entries.sort(Comparator
                .comparingInt(FileEntry::byteSize)
                .thenComparing(FileEntry::relativePath));

        StringBuilder out = new StringBuilder();
        for (FileEntry entry : entries) {
            out.append(entry.byteSize()).append(' ').append(entry.relativePath()).append('\n');
        }
        System.out.print(out);
    }

    private static void collectEntry(Path filePath,
                                     Path srcPath,
                                     CharsetDecoder decoder,
                                     List<FileEntry> entries) {
        String relPath = srcPath.relativize(filePath.toAbsolutePath().normalize()).toString();
        String content;
        try {
            content = readStrictUtf8(filePath, decoder);
        } catch (MalformedInputException e) {
            System.err.println("MalformedInputException in " + relPath);
            return;
        } catch (IOException e) {
            return;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String noComments = removeCommentsLinear(content);
        String cleanedLines = removePackageImportsAndEmptyLines(noComments);
        String trimmed = trimLowCodeChars(cleanedLines);

        int size = trimmed.getBytes(StandardCharsets.UTF_8).length;
        entries.add(new FileEntry(size, relPath));
    }

    private static String readStrictUtf8(Path path, CharsetDecoder decoder) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        decoder.reset();
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeCommentsLinear(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);
        State state = State.NORMAL;
        boolean escaped = false;

        for (int i = 0; i < n; i++) {
            char ch = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case NORMAL -> {
                    if (ch == '"') {
                        state = State.IN_STRING;
                        escaped = false;
                        out.append(ch);
                    } else if (ch == '\'') {
                        state = State.IN_CHAR;
                        escaped = false;
                        out.append(ch);
                    } else if (ch == '/' && next == '/') {
                        state = State.LINE_COMMENT;
                        i++;
                    } else if (ch == '/' && next == '*') {
                        state = State.BLOCK_COMMENT;
                        i++;
                    } else {
                        out.append(ch);
                    }
                }
                case IN_STRING -> {
                    out.append(ch);
                    if (escaped) {
                        escaped = false;
                    } else if (ch == '\\') {
                        escaped = true;
                    } else if (ch == '"') {
                        state = State.NORMAL;
                    }
                }
                case IN_CHAR -> {
                    out.append(ch);
                    if (escaped) {
                        escaped = false;
                    } else if (ch == '\\') {
                        escaped = true;
                    } else if (ch == '\'') {
                        state = State.NORMAL;
                    }
                }
                case LINE_COMMENT -> {
                    if (ch == '\n') {
                        state = State.NORMAL;
                        out.append(ch);
                    }
                }
                case BLOCK_COMMENT -> {
                    if (ch == '*' && next == '/') {
                        state = State.NORMAL;
                        i++;
                    }
                }
            }
        }
        return out.toString();
    }

    private static String removePackageImportsAndEmptyLines(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int lineStart = 0;

        for (int i = 0; i <= n; i++) {
            if (i == n || text.charAt(i) == '\n') {
                int lineEnd = (i > lineStart && text.charAt(i - 1) == '\r') ? i - 1 : i;
                int first = lineStart;
                while (first < lineEnd && text.charAt(first) < 33) {
                    first++;
                }

                boolean emptyOrLowCode = (first == lineEnd);
                if (!emptyOrLowCode && !isPackageOrImport(text, first, lineEnd)) {
                    sb.append(text, lineStart, i);
                    if (i < n) {
                        sb.append('\n');
                    }
                }
                lineStart = i + 1;
            }
        }
        return sb.toString();
    }

    private static boolean isPackageOrImport(String text, int start, int end) {
        int len = end - start;
        if (len >= 8 && text.startsWith("package ", start)) {
            return true;
        }
        if (len == 8 && text.startsWith("package;", start)) {
            return true;
        }
        if (len >= 7 && text.startsWith("import ", start)) {
            return true;
        }
        return len == 7 && text.startsWith("import;", start);
    }

    private static String trimLowCodeChars(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }
        return text.substring(start, end);
    }
}