package by.it.group510902.gordeev.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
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
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class SourceScannerA {

    private static class Item {
        final String path;
        final int size;

        Item(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        // Обход без лишних stat-вызовов: атрибуты приходят вместе с файлом
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (attrs.isRegularFile() && file.getFileName().toString().endsWith(".java")) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        // Чтение множества мелких файлов упирается в диск/антивирус,
        // поэтому читаем параллельно в несколько потоков
        int threads = Math.max(8, Runtime.getRuntime().availableProcessors() * 2);
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Item> items = new ArrayList<>();
        try {
            List<Future<Item>> futures = new ArrayList<>(files.size());
            for (Path file : files) {
                futures.add(pool.submit(() -> process(root, file)));
            }
            for (Future<Item> f : futures) {
                Item item = f.get();
                if (item != null) {
                    items.add(item);
                }
            }
        } finally {
            pool.shutdown();
        }

        items.sort(Comparator.<Item>comparingInt(i -> i.size)
                .thenComparing(i -> i.path));

        StringBuilder out = new StringBuilder();
        for (Item item : items) {
            out.append(item.size).append(' ').append(item.path).append('\n');
        }
        System.out.print(out);
    }

    private static Item process(Path root, Path file) {
        String text;
        try {
            text = read(file);
        } catch (IOException e) {
            return null;
        }
        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return null; // тесты не обрабатываем
        }
        String cleaned = clean(text);
        int size = cleaned.getBytes(StandardCharsets.UTF_8).length;
        return new Item(root.relativize(file).toString(), size);
    }

    // Чтение с игнорированием некорректных байтов (вместо MalformedInputException)
    private static String read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new IOException(e);
        }
    }

    // Один проход O(n): убираем package/import, затем обрезаем символы с кодом < 33
    private static String clean(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            end = (end < 0) ? n : end + 1;
            if (!isHeaderLine(text, pos, end)) {
                sb.append(text, pos, end);
            }
            pos = end;
        }

        int a = 0;
        int b = sb.length();
        while (a < b && sb.charAt(a) < 33) a++;
        while (b > a && sb.charAt(b - 1) < 33) b--;
        return sb.substring(a, b);
    }

    private static boolean isHeaderLine(String t, int from, int to) {
        int i = from;
        while (i < to && (t.charAt(i) <= ' ' || t.charAt(i) == '\uFEFF')) i++;
        return startsWithWord(t, i, to, "package") || startsWithWord(t, i, to, "import");
    }

    private static boolean startsWithWord(String t, int i, int to, String word) {
        int e = i + word.length();
        return e < to && t.startsWith(word, i) && t.charAt(e) <= ' ';
    }
}
