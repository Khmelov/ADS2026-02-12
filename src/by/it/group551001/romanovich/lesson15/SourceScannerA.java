package by.it.group551001.romanovich.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class SourceScannerA {
    private static final Pattern DIRECTIVE = Pattern.compile(
            "(?m)^[ \\t\\f]*(?:package|import)[ \\t\\f]+[^;\\r\\n]*;(?:[ \\t\\f]*(?:\\r\\n|\\r|\\n))?");

    private record FileRecord(int size, String path) {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> files;
        try (var walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();
        }

        List<FileRecord> records = files.parallelStream()
                .map(path -> readFile(root, path))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(FileRecord::size).thenComparing(FileRecord::path))
                .toList();

        StringBuilder output = new StringBuilder();
        for (FileRecord record : records) {
            output.append(record.size()).append(' ').append(record.path()).append('\n');
        }
        System.out.print(output);
    }

    private static FileRecord readFile(Path root, Path path) {
        try {
            String text = Files.readString(path);
            if (text.contains("@" + "Test") || text.contains("org.junit." + "Test")) {
                return null;
            }

            text = DIRECTIVE.matcher(text).replaceAll("");
            text = text.trim();
            return new FileRecord(text.getBytes(StandardCharsets.UTF_8).length, root.relativize(path).toString());
        } catch (IOException e) {
            return null;
        }
    }
}
