package by.it.group551003.molchan.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerA {

    private static class Source {
        final String path;
        final int size;

        Source(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Source> sources = findJavaFiles(root).parallelStream()
                .map(file -> load(root, file))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        sources.sort(Comparator.comparingInt((Source source) -> source.size).thenComparing(source -> source.path));
        for (Source source : sources) {
            System.out.println(source.size + " " + source.path);
        }
    }

    private static List<Path> findJavaFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (!attributes.isDirectory() && file.toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exception) {
                return FileVisitResult.CONTINUE;
            }
        });
        return files;
    }

    private static Source load(Path root, Path file) {
        String text = readText(file);
        if (text == null || text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }
        text = removePackageAndImports(text).trim();
        return new Source(root.relativize(file).toString(), text.getBytes(StandardCharsets.UTF_8).length);
    }

    private static String readText(Path file) {
        try {
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            if (text.startsWith("\uFEFF")) {
                text = text.substring(1);
            }
            return text;
        } catch (IOException e) {
            return null;
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int lineStart = 0;
        while (lineStart < length) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = (lineEnd == -1) ? length : lineEnd + 1;
            if (!isPackageOrImport(text, lineStart, next)) {
                result.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return result.toString();
    }

    private static boolean isPackageOrImport(String text, int from, int to) {
        int i = from;
        while (i < to && text.charAt(i) <= ' ') {
            i++;
        }
        return startsWithWord(text, i, to, "package") || startsWithWord(text, i, to, "import");
    }

    private static boolean startsWithWord(String text, int from, int to, String word) {
        int end = from + word.length();
        return end < to && text.startsWith(word, from) && text.charAt(end) <= ' ';
    }
}
