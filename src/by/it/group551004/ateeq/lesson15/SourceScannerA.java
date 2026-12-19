package by.it.group551004.ateeq.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SourceScannerA {
    static class FileRecord {
        final int size;
        final String path;

        FileRecord(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static Path getRootSrc() {
        Path cur = Path.of(System.getProperty("user.dir"));
        Path found = null;
        boolean searching = true;
        while (cur != null && searching) {
            if (cur.getFileName() != null && cur.getFileName().toString().equals("src")) {
                found = cur;
                searching = false;
            } else if (Files.isDirectory(cur.resolve("src"))) {
                found = cur.resolve("src");
                searching = false;
            } else {
                cur = cur.getParent();
            }
        }
        if (found == null) {
            found = Path.of(System.getProperty("user.dir"), "src");
        }
        return found;
    }

    public static void main(String[] args) {
        Path root = getRootSrc();
        List<Path> javaFiles = new ArrayList<>();
        try (var walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(javaFiles::add);
        } catch (IOException e) {
            // Handled
        }

        List<FileRecord> records = javaFiles.parallelStream().map(p -> {
            FileRecord result = null;
            try {
                byte[] raw = Files.readAllBytes(p);
                String content = new String(raw, StandardCharsets.UTF_8);
                if (!content.contains("@Test") && !content.contains("org.junit.Test")) {
                    StringBuilder sb = new StringBuilder(content.length());
                    String[] lines = content.split("\r?\n");
                    int lineIdx = 0;
                    while (lineIdx < lines.length) {
                        String line = lines[lineIdx];
                        String trimmed = line.trim();
                        if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                            sb.append(line).append("\n");
                        }
                        lineIdx++;
                    }
                    String text = sb.toString();

                    int start = 0;
                    while (start < text.length() && text.charAt(start) < 33) {
                        start++;
                    }
                    int end = text.length();
                    while (end > start && text.charAt(end - 1) < 33) {
                        end--;
                    }
                    text = text.substring(start, end);

                    int size = text.getBytes(StandardCharsets.UTF_8).length;
                    String relPath = root.relativize(p).toString();
                    result = new FileRecord(size, relPath);
                }
            } catch (Exception e) {
                result = null;
            }
            return result;
        }).filter(Objects::nonNull).toList();

        List<FileRecord> sorted = new ArrayList<>(records);
        sorted.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        int i = 0;
        while (i < sorted.size()) {
            FileRecord rec = sorted.get(i);
            System.out.println(rec.size + " " + rec.path);
            i++;
        }
    }
}
