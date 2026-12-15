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

public class SourceScannerA {

    private static class Entry {
        final String path;
        final int size;

        Entry(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    // чтение файла в UTF-8 с заменой некорректных символов вместо MalformedInputException
    private static String readFile(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);
        CharBuffer chars = decoder.decode(ByteBuffer.wrap(bytes));
        return chars.toString();
    }

    // удаление строки package и импортов за один проход, O(n)
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1;
            // начало строки без ведущих пробелов
            int s = pos;
            while (s < next && text.charAt(s) <= ' ' && text.charAt(s) != '\n') {
                s++;
            }
            boolean skip = text.startsWith("package ", s) || text.startsWith("import ", s);
            if (!skip) {
                sb.append(text, pos, next);
            }
            pos = next;
        }
        return sb.toString();
    }

    // удаление символов с кодом < 33 в начале и конце
    private static String trimLow(String text) {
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
                    text = removePackageAndImports(text);
                    text = trimLow(text);
                    int size = text.getBytes(StandardCharsets.UTF_8).length;
                    String relative = root.relativize(file).toString();
                    entries.add(new Entry(relative, size));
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