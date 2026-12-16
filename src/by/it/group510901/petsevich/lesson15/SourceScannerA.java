package by.it.group510901.petsevich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class SourceScannerA {
    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);
        List<FileInfo> results = new ArrayList<>();
        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                String fileName = file.getFileName().toString();
                if (!fileName.endsWith(".java")) {
                    return FileVisitResult.CONTINUE;
                }

                String text;
                try {
                    byte[] bytes = Files.readAllBytes(file);
                    text = new String(bytes, StandardCharsets.UTF_8);
                } catch (IOException e) {
                    return FileVisitResult.CONTINUE;
                }

                if (text.contains("@Test") || text.contains("org.junit.Test"))
                    return FileVisitResult.CONTINUE;

                String processed = processText(text);
                int size = processed.getBytes(StandardCharsets.UTF_8).length;

                String relPath = srcPath.relativize(file).toString();
                results.add(new FileInfo(relPath, size));

                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        results.sort((a, b) -> {
            if (a.size != b.size)
                return Integer.compare(a.size, b.size);
            return a.path.compareTo(b.path);
        });

        for (FileInfo fi : results)
            System.out.println(fi.size + " " + fi.path);
    }

    private static String processText(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int len = text.length();
        while (i < len) {
            int lineStart = i;
            int lineEnd = i;
            while (lineEnd < len && text.charAt(lineEnd) != '\n' && text.charAt(lineEnd) != '\r')
                lineEnd++;

            String line = text.substring(lineStart, lineEnd);
            String trimmed = line.stripLeading();
            boolean isPackage = trimmed.startsWith("package ");
            boolean isImport = trimmed.startsWith("import ");
            if (!isPackage && !isImport)
                sb.append(line);

            i = lineEnd;
            if (i < len) {
                char c = text.charAt(i);
                if (c == '\r') {
                    i++;
                    if (i < len && text.charAt(i) == '\n') i++;
                } else i++;

                if (!isPackage && !isImport)
                    sb.append('\n');
            }
        }
        String noPackageImports = sb.toString();

        int start = 0;
        int end = noPackageImports.length();
        while (start < end && noPackageImports.charAt(start) < 33) start++;
        while (end > start && noPackageImports.charAt(end - 1) < 33) end--;
        return noPackageImports.substring(start, end);
    }

    private static class FileInfo {
        final String path;
        final int size;

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}