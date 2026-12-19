package by.it.group510902.gordeev.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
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

public class SourceScannerB {

    private static final Charset CP1251 = Charset.forName("windows-1251");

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
            text = decode(Files.readAllBytes(file));
        } catch (IOException e) {
            return null;
        }
        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return null; // тесты не обрабатываем
        }
        String cleaned = clean(stripComments(text));
        int size = cleaned.getBytes(StandardCharsets.UTF_8).length;
        return new Item(root.relativize(file).toString(), size);
    }

    // Сначала строгий UTF-8. Если файл не в UTF-8 (MalformedInputException),
    // читаем его как windows-1251: все байты корректно превращаются в символы.
    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, CP1251);
        }
    }

    // Удаление комментариев за один проход O(n).
    // Содержимое строк, символов и текстовых блоков копируется как есть.
    private static String stripComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {
                i += 2;
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) i++;
                i = Math.min(n, i + 2);
            } else if (c == '"' && s.startsWith("\"\"\"", i)) {
                sb.append("\"\"\"");
                i += 3;
                while (i < n) {
                    char d = s.charAt(i);
                    if (d == '\\' && i + 1 < n) {
                        sb.append(d).append(s.charAt(i + 1));
                        i += 2;
                    } else if (s.startsWith("\"\"\"", i)) {
                        sb.append("\"\"\"");
                        i += 3;
                        break;
                    } else {
                        sb.append(d);
                        i++;
                    }
                }
            } else if (c == '"' || c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        sb.append(s.charAt(i));
                        i++;
                    } else if (d == c || d == '\n') {
                        break;
                    }
                }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // Один проход O(n): убираем package, import и пустые строки,
    // затем обрезаем символы с кодом < 33 в начале и в конце
    private static String clean(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            end = (end < 0) ? n : end + 1;
            if (!skipLine(text, pos, end)) {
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

    private static boolean skipLine(String t, int from, int to) {
        int i = from;
        while (i < to && (t.charAt(i) <= ' ' || t.charAt(i) == '\uFEFF')) i++;
        if (i == to) {
            return true; // пустая строка (только пробельные символы)
        }
        return startsWithWord(t, i, to, "package") || startsWithWord(t, i, to, "import");
    }

    private static boolean startsWithWord(String t, int i, int to, String word) {
        int e = i + word.length();
        return e < to && t.startsWith(word, i) && t.charAt(e) <= ' ';
    }
}

