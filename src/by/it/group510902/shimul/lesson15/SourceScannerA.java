package by.it.group510902.shimul.lesson15;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerA {

    private record Entry(int size, String path) {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        if (!Files.exists(root)) return;

        List<Entry> entries;
        try (var walk = Files.walk(root)) {
            entries = walk.filter(p -> p.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .parallel()
                    .map(file -> process(root, file))
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        entries.sort(Comparator.comparingInt(Entry::size).thenComparing(Entry::path));

        StringBuilder out = new StringBuilder(entries.size() * 64);
        for (Entry e : entries) {
            out.append(e.size()).append(' ').append(e.path()).append(System.lineSeparator());
        }
        System.out.print(out);
    }

    private static Entry process(Path root, Path file) {
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
                    .decode(ByteBuffer.wrap(Files.readAllBytes(file)))
                    .toString();

            if (text.contains("@Test") || text.contains("org.junit.Test")) return null;

            text = trimControlChars(removePackageAndImports(text));
            return new Entry(text.getBytes(StandardCharsets.UTF_8).length, root.relativize(file).toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, len = text.length();
        while (i < len) {
            int lineStart = i;
            while (i < len && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) i++;
            if (text.startsWith("package ", i) || text.startsWith("package\t", i)
                    || text.startsWith("import ", i) || text.startsWith("import\t", i)) {
                int semi = text.indexOf(';', i);
                i = (semi == -1) ? len : semi + 1;
                if (i < len && text.charAt(i) == '\r') i++;
                if (i < len && text.charAt(i) == '\n') i++;
            } else {
                int nl = text.indexOf('\n', i);
                i = (nl == -1) ? len : nl + 1;
                sb.append(text, lineStart, i);
            }
        }
        return sb.toString();
    }

    private static String trimControlChars(String text) {
        int start = 0, end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }
}