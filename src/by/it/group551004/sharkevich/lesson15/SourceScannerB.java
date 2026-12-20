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

public class SourceScannerB {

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

            String withoutDecls = stripPackageAndImports(content);

            String withoutComments = removeComments(withoutDecls);

            String withoutBlankLines = removeBlankLines(withoutComments);

            String trimmed = trimLowChars(withoutBlankLines);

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

    private static String removeBlankLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (String line : text.split("\r?\n")) {
            if (!line.trim().isEmpty()) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static String trimLowChars(String text) {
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

    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length();
        int i = 0;
        boolean inBlock = false;
        boolean inLine = false;
        boolean inStr = false;
        boolean inChar = false;

        while (i < n) {
            char c = s.charAt(i);
            if (inLine) {
                if (c == '\n') {
                    inLine = false;
                    sb.append(c);
                }
            } else if (inBlock) {
                if (c == '*' && i + 1 < n && s.charAt(i + 1) == '/') {
                    inBlock = false;
                    i++;
                }
            } else if (inStr) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(s.charAt(i + 1));
                    i++;
                } else if (c == '"') {
                    inStr = false;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(s.charAt(i + 1));
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
            } else {
                if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                    inLine = true;
                    i++;
                } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                    inBlock = true;
                    i++;
                } else {
                    sb.append(c);
                    if (c == '"') inStr = true;
                    else if (c == '\'') inChar = true;
                }
            }
            i++;
        }
        return sb.toString();
    }
}