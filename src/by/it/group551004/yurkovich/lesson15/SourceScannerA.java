package by.it.group551004.yurkovich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {
    private static class FileEntry {
        final int size;
        final String path;

        FileEntry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<FileEntry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                .forEach(p -> {
                    String content = readSafe(p);
                    if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                        return;
                    }
                    String cleaned = stripPackageAndImports(content);
                    cleaned = trimControlChars(cleaned);
                    int byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                    entries.add(new FileEntry(byteSize, root.relativize(p).toString()));
                });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        entries.sort(Comparator.comparingInt((FileEntry e) -> e.size).thenComparing(e -> e.path));
        StringBuilder out = new StringBuilder();
        for (FileEntry entry : entries) {
            out.append(entry.size).append(' ').append(entry.path).append('\n');
        }
        System.out.print(out);
    }

    private static String readSafe(Path p) {
        try {
            byte[] bytes = Files.readAllBytes(p);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return null;
        } catch (IOException e) {
            return null;
        }
    }

    private static String stripPackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            }
            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();
            if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                sb.append(line);
                if (lineEnd < n) {
                    sb.append('\n');
                }
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    private static String trimControlChars(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) {
            start++;
        }
        while (end > start && s.charAt(end - 1) < 33) {
            end--;
        }
        return s.substring(start, end);
    }
}
