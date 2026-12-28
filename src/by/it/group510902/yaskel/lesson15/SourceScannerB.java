package by.it.group510902.yaskel.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public class SourceScannerB {

    private static class Entry {
        final String path;
        final int size;

        Entry(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    // чтение в UTF-8 с заменой битых байтов, без MalformedInputException
    private static String readFile(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
        CharBuffer chars = decoder.decode(ByteBuffer.wrap(bytes));
        return chars.toString();
    }

    // удаление комментариев за один проход, O(n)
    private static String removeComments(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = t.charAt(i);
            if (c == '/' && i + 1 < n && t.charAt(i + 1) == '/') {
                // строчный комментарий: пропускаем до конца строки, перевод строки оставляем
                i += 2;
                while (i < n && t.charAt(i) != '\n') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && t.charAt(i + 1) == '*') {
                // блочный комментарий
                i += 2;
                while (i < n && !(t.charAt(i) == '*' && i + 1 < n && t.charAt(i + 1) == '/')) {
                    i++;
                }
                i = Math.min(n, i + 2);
            } else if (c == '"' && t.startsWith("\"\"\"", i)) {
                // текстовый блок """ ... """
                sb.append("\"\"\"");
                i += 3;
                while (i < n && !t.startsWith("\"\"\"", i)) {
                    if (t.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(t.charAt(i++));
                    }
                    sb.append(t.charAt(i++));
                }
                if (i < n) {
                    sb.append("\"\"\"");
                    i += 3;
                }
            } else if (c == '"' || c == '\'') {
                // строковый или символьный литерал
                sb.append(c);
                i++;
                while (i < n && t.charAt(i) != c && t.charAt(i) != '\n') {
                    if (t.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(t.charAt(i++));
                    }
                    sb.append(t.charAt(i++));
                }
                if (i < n && t.charAt(i) == c) {
                    sb.append(c);
                    i++;
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // удаление строк package/import и пустых строк за один проход, O(n)
    private static String removePackageImportsAndEmptyLines(String t) {
        int n = t.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int end = t.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1;
            int s = pos;
            while (s < next && t.charAt(s) < 33) {
                s++;
            }
            boolean empty = (s == next);
            boolean skip = empty || t.startsWith("package ", s) || t.startsWith("import ", s);
            if (!skip) {
                sb.append(t, pos, next);
            }
            pos = next;
        }
        return sb.toString();
    }

    // удаление символов с кодом < 33 в начале и конце
    private static String trimLow(String t) {
        int start = 0;
        int end = t.length();
        while (start < end && t.charAt(start) < 33) {
            start++;
        }
        while (end > start && t.charAt(end - 1) < 33) {
            end--;
        }
        return t.substring(start, end);
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Entry> entries = new ArrayList<>();

        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (!file.toString().endsWith(".java")) {
                    return FileVisitResult.CONTINUE;
                }
                try {
                    String text = readFile(file);
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        return FileVisitResult.CONTINUE;
                    }
                    text = removeComments(text);
                    text = removePackageImportsAndEmptyLines(text);
                    text = trimLow(text);
                    int size = text.getBytes(StandardCharsets.UTF_8).length;
                    entries.add(new Entry(root.relativize(file).toString(), size));
                } catch (IOException e) {
                    // нечитаемые файлы пропускаем
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        entries.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        StringBuilder out = new StringBuilder();
        for (Entry e : entries) {
            out.append(e.size).append(' ').append(e.path).append('\n');
        }
        System.out.print(out);
    }
}