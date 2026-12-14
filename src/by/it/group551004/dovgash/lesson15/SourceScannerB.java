package by.it.group551004.dovgash.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerB {

    private static class Entry {
        final int size;
        final String path;

        Entry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        List<Entry> entries = files.parallelStream()
                .map(file -> process(root, file))
                .filter(Objects::nonNull)
                .sorted(Comparator.<Entry>comparingInt(e -> e.size)
                        .thenComparing(e -> e.path))
                .collect(Collectors.toList());

        StringBuilder out = new StringBuilder();
        String nl = System.lineSeparator();
        for (Entry e : entries) {
            out.append(e.size).append(' ').append(e.path).append(nl);
        }
        System.out.print(out);
        System.out.flush();
    }

    private static Entry process(Path root, Path file) {
        String text;
        try {
            text = readText(file);
        } catch (IOException e) {
            return null;
        }

        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }

        text = removeComments(text);
        text = removeHeaderAndEmptyLines(text);
        text = trimControlChars(text);

        int size = text.getBytes(StandardCharsets.UTF_8).length;
        return new Entry(size, root.relativize(file).toString());
    }

    private static String readText(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            Charset fallback;
            try {
                fallback = Charset.forName("windows-1251");
            } catch (RuntimeException ex) {
                fallback = StandardCharsets.ISO_8859_1;
            }
            return new String(bytes, fallback);
        }
    }

    private static String removeComments(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = t.charAt(i);
            char next = i + 1 < n ? t.charAt(i + 1) : '\0';
            if (c == '/' && next == '/') {
                i += 2;
                while (i < n && t.charAt(i) != '\n' && t.charAt(i) != '\r') {
                    i++;
                }
            } else if (c == '/' && next == '*') {
                i += 2;
                while (i < n && !(t.charAt(i) == '*' && i + 1 < n && t.charAt(i + 1) == '/')) {
                    i++;
                }
                i = Math.min(n, i + 2);
            } else if (c == '"' && t.startsWith("\"\"\"", i)) {
                int end = skipTextBlock(t, i);
                sb.append(t, i, end);
                i = end;
            } else if (c == '"' || c == '\'') {
                int end = skipQuoted(t, i, c);
                sb.append(t, i, end);
                i = end;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    private static int skipQuoted(String t, int start, char quote) {
        int n = t.length();
        int j = start + 1;
        while (j < n) {
            char d = t.charAt(j);
            if (d == '\\') {
                j += 2;
            } else if (d == quote) {
                return j + 1;
            } else if (d == '\n') {
                return j;
            } else {
                j++;
            }
        }
        return n;
    }

    private static int skipTextBlock(String t, int start) {
        int n = t.length();
        int j = start + 3;
        while (j < n) {
            char d = t.charAt(j);
            if (d == '\\') {
                j += 2;
            } else if (d == '"' && t.startsWith("\"\"\"", j)) {
                return j + 3;
            } else {
                j++;
            }
        }
        return n;
    }

    private static String removeHeaderAndEmptyLines(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int lineStart = 0;
        while (lineStart < n) {
            int lineEnd = lineStart;
            while (lineEnd < n && text.charAt(lineEnd) != '\n') {
                lineEnd++;
            }
            if (lineEnd < n) {
                lineEnd++;
            }
            if (!isSkippedLine(text, lineStart, lineEnd)) {
                sb.append(text, lineStart, lineEnd);
            }
            lineStart = lineEnd;
        }
        return sb.toString();
    }

    private static boolean isSkippedLine(String text, int from, int to) {
        int i = from;
        while (i < to && text.charAt(i) < 33) {
            i++;
        }
        if (i == to) {
            return true;
        }
        return startsWithWord(text, i, to, "package")
                || startsWithWord(text, i, to, "import");
    }

    private static boolean startsWithWord(String text, int i, int to, String word) {
        int end = i + word.length();
        if (end > to || !text.startsWith(word, i)) {
            return false;
        }
        return end == to || text.charAt(end) < 33;
    }

    private static String trimControlChars(String text) {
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