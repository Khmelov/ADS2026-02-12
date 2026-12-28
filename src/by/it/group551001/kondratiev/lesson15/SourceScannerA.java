package by.it.group551001.kondratiev.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class SourceScannerA {

    private static final Pattern PACKAGE_IMPORT = Pattern.compile(
            "(?m)^\\s*(package|import)\\s+[^;]+;[^\\S\\r\\n]*"
    );

    private static String trimControl(String text) {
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

    public static void main(String[] args) throws IOException {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Path.of(src);

        List<FileInfo> files = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {

            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            String text = Files.readString(
                                    path, StandardCharsets.UTF_8
                            );

                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            text = PACKAGE_IMPORT.matcher(text)
                                    .replaceAll("");

                            text = trimControl(text);

                            int size = text.getBytes(
                                    StandardCharsets.UTF_8
                            ).length;

                            String relativePath = srcPath.relativize(path).toString();

                            files.add(new FileInfo(size, relativePath));

                        } catch (MalformedInputException e) {
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }

        files.sort(
                Comparator.comparingInt(FileInfo::size)
                        .thenComparing(FileInfo::path)
        );

        for (FileInfo file : files) {
            System.out.println(file.size() + " " + file.path());
        }
    }

    private record FileInfo(int size, String path) {
    }
}
