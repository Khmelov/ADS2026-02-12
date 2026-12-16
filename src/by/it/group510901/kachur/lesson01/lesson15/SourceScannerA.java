package by.it.group510901.kachur.lesson01.lesson15;



import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private record FileEntry(int byteSize, String relativePath) {
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src).toAbsolutePath().normalize();

        if (!Files.isDirectory(srcPath)) {
            return;
        }

        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);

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
        String content = readIgnoringMalformed(filePath, decoder);
        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String withoutPkgAndImports = removePackageAndImportsLinear(content);
        String trimmed = trimLowCodeChars(withoutPkgAndImports);

        int size = trimmed.getBytes(StandardCharsets.UTF_8).length;
        String relPath = srcPath.relativize(filePath.toAbsolutePath().normalize()).toString();
        entries.add(new FileEntry(size, relPath));
    }

    private static String readIgnoringMalformed(Path path, CharsetDecoder decoder) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            decoder.reset();
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String removePackageAndImportsLinear(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int lineStart = 0;

        for (int i = 0; i <= n; i++) {
            if (i == n || text.charAt(i) == '\n') {
                int lineEnd = (i > lineStart && text.charAt(i - 1) == '\r') ? i - 1 : i;
                int first = lineStart;
                while (first < lineEnd && text.charAt(first) <= ' ') {
                    first++;
                }

                if (!isPackageOrImport(text, first, lineEnd)) {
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