package by.it.group551001.romanovich.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class SourceScannerB {
    private static final Pattern DIRECTIVE = Pattern.compile(
            "(?m)^[ \\t\\f]*(?:package|import)[ \\t\\f]+[^;\\r\\n]*;(?:[ \\t\\f]*(?:\\r\\n|\\r|\\n))?");
    private static final Pattern EMPTY_LINE =
            Pattern.compile("(?m)^[ \\t\\f]*(?:\\r\\n|\\r|\\n)");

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
            text = removeComments(text).trim();
            text = EMPTY_LINE.matcher(text).replaceAll("");
            return new FileRecord(text.getBytes(StandardCharsets.UTF_8).length, root.relativize(path).toString());
        } catch (IOException e) {
            return null;
        }
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int index = 0;
        while (index < text.length()) {
            if (text.startsWith("//", index)) {
                index += 2;
                while (index < text.length() && text.charAt(index) != '\n' && text.charAt(index) != '\r') {
                    index++;
                }
            } else if (text.startsWith("/*", index)) {
                int end = text.indexOf("*/", index + 2);
                index = end < 0 ? text.length() : end + 2;
            } else {
                char current = text.charAt(index);
                int end = index + 1;
                if (current == '"' || current == '\'') {
                    String delimiter = text.startsWith("\"\"\"", index)
                            ? "\"\"\"" : String.valueOf(current);
                    end = literalEnd(text, index + delimiter.length(), delimiter);
                }
                result.append(text, index, end);
                index = end;
            }
        }
        return result.toString();
    }

    private static int literalEnd(String text, int index, String delimiter) {
        while (index < text.length()) {
            if (text.startsWith(delimiter, index)) {
                return index + delimiter.length();
            }
            if (text.charAt(index) == '\\' && index + 1 < text.length()) {
                index++;
            }
            index++;
        }
        return index;
    }
}
