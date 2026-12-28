package by.it.group551004.kondratova.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class SourceScannerB {

    static class FileRecord {
        int size;
        String path;

        FileRecord(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    private static final Pattern COMMENTS = Pattern.compile(
            "\"(?:\\\\.|[^\"\\\\])*\""
                    + "|'(?:\\\\.|[^'\\\\])*'"
                    + "|/\\*[\\s\\S]*?\\*/"
                    + "|//[^\\r\\n]*"
    );

    static String removeComments(String text) {

        Matcher matcher = COMMENTS.matcher(text);
        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String part = matcher.group();

            if (part.startsWith("/")) {
                matcher.appendReplacement(result, "");
            } else {
                matcher.appendReplacement(
                        result, Matcher.quoteReplacement(part));
            }
        }

        matcher.appendTail(result);

        return result.toString();
    }

    public static void main(String[] args) throws IOException {

        Path root = Path.of(System.getProperty("user.dir"), "src");

        List<FileRecord> records = new ArrayList<>();

        try (Stream<Path> files = Files.walk(root)) {

            files.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String text = Files.readString(p);

                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            text = text.replaceAll(
                                    "(?m)^[\\t ]*(package|import)\\s+[^;]*;[\\t ]*\\r?\\n?", "");

                            text = removeComments(text);

                            text = text.replaceAll(
                                    "(?m)^[\\t ]*\\r?\\n", "");

                            text = text.replaceAll(
                                    "^[\\x00-\\x20]+|[\\x00-\\x20]+$", "");

                            int size = text.getBytes(
                                    StandardCharsets.UTF_8).length;

                            records.add(new FileRecord(
                                    size,
                                    root.relativize(p).toString()
                            ));

                        } catch (IOException ignored) {
                        }
                    });
        }

        records.sort(
                Comparator.comparingInt((FileRecord r) -> r.size)
                        .thenComparing(r -> r.path)
        );

        for (FileRecord record : records) {
            System.out.println(record.size + " " + record.path);
        }
    }
}