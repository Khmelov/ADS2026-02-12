package by.it.group510901.sidorov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private record Item(String path, int size) {
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);
        List<Item> items = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .forEach(p -> {
                        try {
                            // Читаем байты и декодируем сами: некорректные последовательности
                            // заменяются на U+FFFD, MalformedInputException не возникает
                            byte[] bytes = Files.readAllBytes(p);
                            String text = new String(bytes, StandardCharsets.UTF_8);

                            // Файлы с тестами пропускаем
                            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                return;
                            }

                            String cleaned = clean(text);
                            int size = cleaned.getBytes(StandardCharsets.UTF_8).length;
                            items.add(new Item(root.relativize(p).toString(), size));
                        } catch (IOException e) {
                            // Нечитаемые файлы игнорируем
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        items.sort(Comparator.comparingInt(Item::size)
                .thenComparing(Item::path));

        StringBuilder out = new StringBuilder();
        for (Item item : items) {
            out.append(item.size()).append(' ').append(item.path()).append('\n');
        }
        System.out.print(out);
    }


     // Удаляет строки package и import за один проход O(n),
     // затем обрезает символы с кодом < 33 в начале и конце текста.
    private static String clean(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);

        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1; // начало следующей строки

            // первый значащий символ строки
            int i = pos;
            while (i < next && text.charAt(i) <= ' ') {
                i++;
            }
            boolean skip = startsWithWord(text, i, next, "package")
                    || startsWithWord(text, i, next, "import");

            if (!skip) {
                sb.append(text, pos, next);
            }
            pos = next;
        }

        // Обрезка символов с кодом < 33 с обоих концов
        int start = 0;
        int finish = sb.length();
        while (start < finish && sb.charAt(start) < 33) {
            start++;
        }
        while (finish > start && sb.charAt(finish - 1) < 33) {
            finish--;
        }
        return sb.substring(start, finish);
    }

    private static boolean startsWithWord(String s, int from, int limit, String word) {
        int len = word.length();
        if (from + len >= limit) {
            return false;
        }
        if (!s.startsWith(word, from)) {
            return false;
        }
        char c = s.charAt(from + len);
        return c <= ' ' || c == ';'; // "package x;" / "import x;" / "import static ..."
    }
}