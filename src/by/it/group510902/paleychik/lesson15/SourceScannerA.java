package by.it.group510902.paleychik.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

    private static class FileData {
        final int byteSize;
        final String relativePath;

        FileData(int byteSize, String relativePath) {
            this.byteSize = byteSize;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        List<FileData> results = new ArrayList<>();

        try {
            Files.walkFileTree(srcPath, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path p, BasicFileAttributes attrs) {
                    if (p.toString().endsWith(".java")) {
                        try {
                            String content = Files.readString(p);
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return FileVisitResult.CONTINUE;
                            }

                            String processed = processContent(content);
                            int size = processed.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(p).toString();
                            results.add(new FileData(size, relPath));
                        } catch (MalformedInputException ignored) {
                            // Игнорируем файлы с некорректной кодировкой, как и в тесте
                        } catch (IOException ignored) {
                        }
                    }
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingInt((FileData f) -> f.byteSize)
                .thenComparing(f -> f.relativePath));

        StringBuilder out = new StringBuilder(results.size() * 48);
        for (FileData data : results) {
            out.append(data.byteSize).append(' ').append(data.relativePath).append('\n');
        }
        System.out.print(out);
    }

    private static String processContent(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && text.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < len && text.charAt(i) == '\n') {
                i++;
            }

            int trimmedStart = lineStart;
            while (trimmedStart < lineEnd && text.charAt(trimmedStart) <= ' ') {
                trimmedStart++;
            }

            boolean isPackage = text.startsWith("package ", trimmedStart)
                    || text.startsWith("package\t", trimmedStart);
            boolean isImport = text.startsWith("import ", trimmedStart)
                    || text.startsWith("import\t", trimmedStart);

            if (!isPackage && !isImport) {
                sb.append(text, lineStart, i);
            }
        }

        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }
}