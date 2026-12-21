package by.it.group551003.hirzhon.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    private static final ThreadLocal<CharsetDecoder> DECODER = ThreadLocal.withInitial(() ->
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
    );

    private static final class FileMetric {
        final String relativePath;
        final int byteLength;

        FileMetric(String relativePath, int byteLength) {
            this.relativePath = relativePath;
            this.byteLength = byteLength;
        }
    }

    private static String decodeUtf8Safely(Path file) throws IOException {
        byte[] raw = Files.readAllBytes(file);
        CharsetDecoder decoder = DECODER.get();
        decoder.reset();
        return decoder.decode(ByteBuffer.wrap(raw)).toString();
    }

    private static String stripPackageAndImports(String source) {
        StringBuilder cleaned = new StringBuilder(source.length());
        int n = source.length();
        int lineStart = 0;
        for (int i = 0; i <= n; i++) {
            if (i == n || source.charAt(i) == '\n') {
                int lineEnd = i;
                int p = lineStart;
                while (p < lineEnd && source.charAt(p) <= ' ') {
                    p++;
                }
                boolean skip = startsWithKeyword(source, p, lineEnd, "package ")
                        || startsWithKeyword(source, p, lineEnd, "package\t")
                        || startsWithKeyword(source, p, lineEnd, "import ")
                        || startsWithKeyword(source, p, lineEnd, "import\t");
                if (!skip) {
                    cleaned.append(source, lineStart, lineEnd);
                    if (i < n) cleaned.append('\n');
                }
                lineStart = i + 1;
            }
        }
        return trimLowAscii(cleaned);
    }

    private static boolean startsWithKeyword(String text, int offset, int limit, String prefix) {
        int len = prefix.length();
        if (offset + len > limit) return false;
        return text.regionMatches(offset, prefix, 0, len);
    }

    private static String trimLowAscii(CharSequence seq) {
        int left = 0;
        int right = seq.length();
        while (left < right && seq.charAt(left) < 33) {
            left++;
        }
        while (right > left && seq.charAt(right - 1) < 33) {
            right--;
        }
        return seq.subSequence(left, right).toString();
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Path> javaFiles;

        try (Stream<Path> walk = Files.walk(root)) {
            javaFiles = walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p))
                    .collect(Collectors.toList());
        } catch (IOException ignored) {
            return;
        }

        List<FileMetric> metrics = javaFiles.parallelStream()
                .map(p -> {
                    try {
                        String content = decodeUtf8Safely(p);
                        if (content.contains("@Test") || content.contains("org.junit.Test")) return null;
                        String processed = stripPackageAndImports(content);
                        int bytes = processed.getBytes(StandardCharsets.UTF_8).length;
                        return new FileMetric(root.relativize(p).toString(), bytes);
                    } catch (IOException ignored) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt((FileMetric m) -> m.byteLength)
                        .thenComparing(m -> m.relativePath))
                .collect(Collectors.toList());

        StringBuilder out = new StringBuilder(metrics.size() * 64);
        for (FileMetric m : metrics) {
            out.append(m.byteLength).append(' ').append(m.relativePath).append('\n');
        }
        System.out.print(out);
    }
}
