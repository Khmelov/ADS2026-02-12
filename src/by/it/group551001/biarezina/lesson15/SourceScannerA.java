package by.it.group551001.biarezina.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        if (!Files.exists(root)) {
            return;
        }

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String content = Files.readString(p, StandardCharsets.UTF_8);

                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            String processed = removePackageAndImports(content);
                            processed = trimLowChars(processed);

                            int size = processed.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = root.relativize(p).toString();
                            results.add(new FileInfo(size, relPath));

                        } catch (MalformedInputException ignored) {
                            // Игнорируем файлы с некорректной кодировкой
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        results.sort((a, b) -> {
            int cmp = Integer.compare(a.size, b.size);
            return cmp != 0 ? cmp : a.path.compareTo(b.path);
        });

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.path);
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        while (i < n) {
            int lineStart = i;
            while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                i++;
            }
            int lineEnd = i;

            if (i < n && text.charAt(i) == '\r') {
                i++;
                if (i < n && text.charAt(i) == '\n') {
                    i++;
                }
            } else if (i < n && text.charAt(i) == '\n') {
                i++;
            }

            // Пропускаем начальные пробелы в строке для проверки package / import
            int firstNonSpace = lineStart;
            while (firstNonSpace < lineEnd && text.charAt(firstNonSpace) <= ' ') {
                firstNonSpace++;
            }

            if (startsWithKeyword(text, firstNonSpace, lineEnd, "package") ||
                    startsWithKeyword(text, firstNonSpace, lineEnd, "import")) {
                continue;
            }

            sb.append(text, lineStart, i);
        }

        return sb.toString();
    }

    private static boolean startsWithKeyword(String text, int start, int end, String keyword) {
        int kwLen = keyword.length();
        if (end - start < kwLen) {
            return false;
        }
        if (!text.regionMatches(start, keyword, 0, kwLen)) {
            return false;
        }
        return end - start == kwLen || text.charAt(start + kwLen) <= ' ' || text.charAt(start + kwLen) == ';';
    }

    private static String trimLowChars(String s) {
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) < 33) {
            start++;
        }
        while (end > start && s.charAt(end - 1) < 33) {
            end--;
        }
        return s.substring(start, end);
    }

    private static class FileInfo {
        final int size;
        final String path;

        FileInfo(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }
}