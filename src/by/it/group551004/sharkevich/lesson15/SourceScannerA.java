package by.it.group551004.sharkevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class SourceScannerA {

    private record FileRecord(int size, String path) {}

    public static void main(String[] args) {
        String srcDir = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(srcDir);

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(root)) {
            javaFiles = walk
                    .filter(p -> p.toString().endsWith(".java"))
                    .toList();
        } catch (IOException ex) {
            return;
        }

        List<FileRecord> records = javaFiles.parallelStream()
                .map(path -> processFile(path, root))
                .filter(Objects::nonNull)
                .toList();

        records.stream()
                .sorted(Comparator.comparingInt(FileRecord::size)
                        .thenComparing(FileRecord::path))
                .forEach(r -> System.out.println(r.size() + " " + r.path()));
    }

    private static FileRecord processFile(Path path, Path root) {
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                return null;
            }

            String withoutPackageAndImports = stripPackageAndImports(content);
            String trimmed = trimLeadingAndTrailingLowChars(withoutPackageAndImports);
            int size = trimmed.getBytes(StandardCharsets.UTF_8).length;
            String relativePath = root.relativize(path).toString();
            return new FileRecord(size, relativePath);
        } catch (Exception e) {
            return null;
        }
    }

    private static String stripPackageAndImports(String content) {
        StringBuilder sb = new StringBuilder(content.length());
        for (String line : content.split("\r?\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private static String trimLeadingAndTrailingLowChars(String text) {
        int begin = 0;
        while (begin < text.length() && text.charAt(begin) < 33) {
            begin++;
        }
        int finish = text.length();
        while (finish > begin && text.charAt(finish - 1) < 33) {
            finish--;
        }
        return text.substring(begin, finish);
    }
}