package by.it.group551003.molchan.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerB {

    private static class Source {
        final String path;
        final int size;

        Source(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Source> sources = findJavaFiles(root).parallelStream()
                .map(file -> load(root, file))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        sources.sort(Comparator.comparingInt((Source source) -> source.size).thenComparing(source -> source.path));
        for (Source source : sources) {
            System.out.println(source.size + " " + source.path);
        }
    }

    private static List<Path> findJavaFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (!attributes.isDirectory() && file.toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exception) {
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private static Source load(Path root, Path file) {
        String text = readText(file);
        if (text == null || text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }
        text = removePackageAndImports(text);
        text = removeComments(text);
        text = text.trim();
        text = removeEmptyLines(text);
        return new Source(root.relativize(file).toString(), text.getBytes(StandardCharsets.UTF_8).length);
    }

    private static String readText(Path file) {
        byte[] bytes;
        try {
            bytes = Files.readAllBytes(file);
        } catch (IOException e) {
            return null;
        }
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            text = new String(bytes, Charset.forName("windows-1251"));
        }
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }
        return text;
    }

    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int lineStart = 0;
        while (lineStart < length) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = (lineEnd == -1) ? length : lineEnd + 1;
            if (!isPackageOrImport(text, lineStart, next)) {
                result.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return result.toString();
    }

    private static boolean isPackageOrImport(String text, int from, int to) {
        int i = from;
        while (i < to && text.charAt(i) <= ' ') {
            i++;
        }
        return startsWithWord(text, i, to, "package") || startsWithWord(text, i, to, "import");
    }

    private static boolean startsWithWord(String text, int from, int to, String word) {
        int end = from + word.length();
        return end < to && text.startsWith(word, from) && text.charAt(end) <= ' ';
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '"') {
                int end = endOfString(text, i);
                result.append(text, i, end);
                i = end;
            } else if (c == '\'') {
                int end = endOfChar(text, i);
                result.append(text, i, end);
                i = end;
            } else if (text.startsWith("//", i)) {
                i = endOfLineComment(text, i);
            } else if (text.startsWith("/*", i)) {
                int end = text.indexOf("*/", i + 2);
                i = (end == -1) ? length : end + 2;
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    private static int endOfString(String text, int start) {
        int length = text.length();
        if (text.startsWith("\"\"\"", start)) {
            int i = start + 3;
            while (i < length && !text.startsWith("\"\"\"", i)) {
                if (text.charAt(i) == '\\') {
                    i++;
                }
                i++;
            }
            return Math.min(length, i + 3);
        }
        int i = start + 1;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
            } else if (c == '"') {
                return i + 1;
            } else if (c == '\n' || c == '\r') {
                return i;
            } else {
                i++;
            }
        }
        return length;
    }

    private static int endOfChar(String text, int start) {
        int length = text.length();
        int i = start + 1;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '\\') {
                i += 2;
            } else if (c == '\'') {
                return i + 1;
            } else if (c == '\n' || c == '\r') {
                return i;
            } else {
                i++;
            }
        }
        return length;
    }

    private static int endOfLineComment(String text, int start) {
        int length = text.length();
        int i = start + 2;
        while (i < length && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
            i++;
        }
        return i;
    }

    private static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int lineStart = 0;
        while (lineStart < length) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = (lineEnd == -1) ? length : lineEnd + 1;
            if (!isBlank(text, lineStart, next)) {
                result.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return result.toString();
    }

    private static boolean isBlank(String text, int from, int to) {
        for (int i = from; i < to; i++) {
            if (text.charAt(i) > ' ') {
                return false;
            }
        }
        return true;
    }
}
