package by.it.group551002.romanovichn.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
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

    private static class FileData {
        final long size;
        final String relativePath;

        FileData(long size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    private static String readFileIgnoringErrors(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && text.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < len && text.charAt(i) == '\n') {
                i++;
            }

            int firstNonSpace = lineStart;
            while (firstNonSpace < lineEnd && text.charAt(firstNonSpace) <= 32) {
                firstNonSpace++;
            }

            if (!startsWithKeyword(text, firstNonSpace, lineEnd, "package") &&
                    !startsWithKeyword(text, firstNonSpace, lineEnd, "import")) {
                sb.append(text, lineStart, i);
            }
        }
        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int start, int end, String keyword) {
        int kwLen = keyword.length();
        if (end - start < kwLen || !text.regionMatches(start, keyword, 0, kwLen)) {
            return false;
        }
        if (end - start == kwLen) {
            return true;
        }
        char next = text.charAt(start + kwLen);
        return next <= 32 || next == ';';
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
        return start > end ? "" : text.substring(start, end + 1);
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);
        if (!Files.exists(srcPath)) {
            return;
        }

        List<FileData> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(file -> {
                        try {
                            String rawContent = readFileIgnoringErrors(file);
                            if (rawContent.contains("@Test") || rawContent.contains("org.junit.Test")) {
                                return;
                            }

                            String cleaned = removePackageAndImports(rawContent);
                            cleaned = trimControlChars(cleaned);

                            long byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(file).toString();
                            results.add(new FileData(byteSize, relPath));
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingLong((FileData f) -> f.size)
                .thenComparing(f -> f.relativePath));

        for (FileData data : results) {
            System.out.println(data.size + " " + data.relativePath);
        }
    }
}
