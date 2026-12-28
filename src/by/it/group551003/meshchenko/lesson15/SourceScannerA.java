package by.it.group551003.meshchenko.lesson15;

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
import java.util.List;

public class SourceScannerA {
    static class FileRecord {
        final int size;
        final String path;
        FileRecord(int size, String path) { this.size = size; this.path = path; }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Path> javaFiles = new ArrayList<>();
        try (var walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(javaFiles::add);
        } catch (IOException e) {
            return;
        }

        List<FileRecord> records = new ArrayList<>();
        for (Path p : javaFiles) {
            FileRecord rec = process(root, p);
            if (rec != null) records.add(rec);
        }

        records.sort((a, b) ->
                a.size != b.size ? Integer.compare(a.size, b.size)
                        : a.path.compareTo(b.path));
        for (FileRecord r : records) System.out.println(r.size + " " + r.path);
    }

    private static FileRecord process(Path root, Path file) {
        byte[] raw;
        try {
            raw = Files.readAllBytes(file);
        } catch (IOException e) {
            return null;
        }


        String content;
        try {
            CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            content = dec.decode(ByteBuffer.wrap(raw)).toString();
        } catch (CharacterCodingException e) {
            return null;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) return null;


        int n = content.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            int lineStart = i;
            while (i < n && content.charAt(i) != '\n') i++;
            int lineEnd = i;

            int s = lineStart;
            while (s < lineEnd && content.charAt(s) <= ' ') s++;
            boolean skip = (s < lineEnd) && (
                    content.startsWith("package ", s) ||
                            content.startsWith("import ", s));
            if (!skip) {
                sb.append(content, lineStart, lineEnd);
                sb.append('\n');
            }
            if (i < n) i++;
        }


        int start = 0, end = sb.length();
        while (start < end && sb.charAt(start) < 33) start++;
        while (end > start && sb.charAt(end - 1) < 33) end--;

        String text = sb.substring(start, end);
        int size = text.getBytes(StandardCharsets.UTF_8).length;
        return new FileRecord(size, root.relativize(file).toString());
    }
}