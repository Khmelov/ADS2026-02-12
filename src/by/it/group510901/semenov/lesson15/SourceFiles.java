package by.it.group510901.semenov.lesson15;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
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
import java.util.concurrent.ForkJoinPool;

final class SourceFiles {
    record Source(String path, String text) {}
    private record FileSize(String path, int bytes) {}

    static List<Source> read(boolean removeComments) {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> paths = new ArrayList<>();
        if (!Files.isDirectory(root)) return List.of();
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override public FileVisitResult visitFile(Path path, BasicFileAttributes attributes) {
                    if (attributes.isRegularFile() && path.toString().endsWith(".java")) paths.add(path);
                    return FileVisitResult.CONTINUE;
                }

                @Override public FileVisitResult visitFileFailed(Path file, IOException error) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException unreadableRoot) {
            throw new UncheckedIOException(unreadableRoot);
        }
        try (ForkJoinPool readers = new ForkJoinPool(12)) {
            return readers.submit(() -> paths.parallelStream()
                    .map(path -> readFile(root, path, removeComments))
                    .filter(java.util.Objects::nonNull)
                    .toList()).join();
        }
    }

    private static Source readFile(Path root, Path path, boolean removeComments) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE);
            String text = decoder.decode(ByteBuffer.wrap(bytes)).toString();

            if (text.contains("@Test") || text.contains("org.junit.Test")) return null;

            return new Source(root.relativize(path).toString(),
                    JavaSource.clean(text, removeComments));
        } catch (IOException unreadableFile) {
            return null;
        }
    }

    static void printSizes(boolean removeComments) {
        List<FileSize> files = new ArrayList<>();
        for (Source source : read(removeComments)) {
            String text = removeComments
                    ? JavaSource.removeBlankLines(source.text())
                    : source.text();
            files.add(new FileSize(source.path(),
                    text.getBytes(StandardCharsets.UTF_8).length));
        }
        files.sort(Comparator.comparingInt(FileSize::bytes).thenComparing(FileSize::path));
        StringBuilder output = new StringBuilder();
        for (FileSize file : files) {
            output.append(file.bytes()).append(' ').append(file.path()).append('\n');
        }
        System.out.print(output);
    }
}
