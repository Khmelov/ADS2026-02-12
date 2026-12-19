package by.it.group510901.poltorak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class FileEntry {
        final int size;
        final String relativePath;

        FileEntry(int size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    private static final ThreadLocal<CharsetDecoder> DECODER = ThreadLocal.withInitial(() ->
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
    );

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(srcPath)) {
            javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            return;
        }

        List<FileEntry> entries = javaFiles.parallelStream()
                .map(path -> processFile(srcPath, path))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt((FileEntry e) -> e.size)
                        .thenComparing(e -> e.relativePath))
                .collect(Collectors.toList());

        StringBuilder out = new StringBuilder(entries.size() * 48);
        for (FileEntry entry : entries) {
            out.append(entry.size).append(' ').append(entry.relativePath).append('\n');
        }
        System.out.print(out);
    }

    private static FileEntry processFile(Path srcPath, Path path) {
        String content = readFileIgnoreMalformed(path);
        if (content == null) {
            return null;
        }
        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return null;
        }
        String withoutPkgAndImports = removePackageAndImports(content);
        String cleaned = trimControlChars(withoutPkgAndImports);

        int byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
        String relPath = srcPath.relativize(path).toString();

        return new FileEntry(byteSize, relPath);
    }

    private static String readFileIgnoreMalformed(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = DECODER.get();
            decoder.reset();
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String removePackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;

        while (i < n) {
            int lineStart = i;

            while (i < n && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) {
                i++;
            }

            if (isKeywordAt(text, i, "package") || isKeywordAt(text, i, "import")) {
                while (i < n && text.charAt(i) != ';') {
                    i++;
                }
                if (i < n && text.charAt(i) == ';') {
                    i++;
                }
                while (i < n && (text.charAt(i) == ' ' || text.charAt(i) == '\t' || text.charAt(i) == '\r')) {
                    i++;
                }
                if (i < n && text.charAt(i) == '\n') {
                    i++;
                }
            } else {
                i = lineStart;
                while (i < n && text.charAt(i) != '\n') {
                    sb.append(text.charAt(i));
                    i++;
                }
                if (i < n && text.charAt(i) == '\n') {
                    sb.append('\n');
                    i++;
                }
            }
        }

        return sb.toString();
    }

    private static boolean isKeywordAt(String text, int pos, String keyword) {
        int len = keyword.length();
        if (pos + len > text.length() || !text.startsWith(keyword, pos)) {
            return false;
        }
        if (pos + len == text.length()) {
            return true;
        }
        char next = text.charAt(pos + len);
        return next <= ' ' || next == ';';
    }

    private static String trimControlChars(String text) {
        int start = 0;
        int end = text.length() - 1;

        while (start <= end && text.charAt(start) < 33) {
            start++;
        }
        while (end >= start && text.charAt(end) < 33) {
            end--;
        }

        return text.substring(start, end + 1);
    }
}