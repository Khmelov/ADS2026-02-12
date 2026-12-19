package by.it.group510902.kozak.lesson15;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    // Одна запись результата: относительный путь и размер текста в байтах
    static class Item {
        String path;
        int size;

        Item(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<Item> items = new ArrayList<>();

        // Обходим src и все подкаталоги (только чтение)
        try (Stream<Path> stream = Files.walk(srcPath)) {
            List<Path> files = new ArrayList<>();
            stream.filter(p -> p.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .forEach(files::add);

            for (Path file : files) {
                // Читаем байты и сами превращаем в строку.
                // new String(...) не бросает MalformedInputException:
                // неправильные байты просто заменяются на символ '\uFFFD'.
                byte[] bytes = Files.readAllBytes(file);
                String text = new String(bytes, StandardCharsets.UTF_8);

                // Тесты пропускаем
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    continue;
                }

                text = removePackageAndImports(text);
                text = trimLowChars(text);

                int size = text.getBytes(StandardCharsets.UTF_8).length;
                String relative = srcPath.relativize(file).toString();
                items.add(new Item(relative, size));
            }
        }

        // Сортировка: сначала по размеру, при равенстве - по пути
        items.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        for (Item item : items) {
            System.out.println(item.size + " " + item.path);
        }
    }

    // Удаляет строки package и import за один проход по тексту: O(n)
    static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder();
        int start = 0;
        int n = text.length();

        while (start < n) {
            int end = text.indexOf('\n', start);
            if (end == -1) {
                end = n - 1; // последняя строка без \n
            }
            // строка от start до end включительно (вместе с переводом строки)
            String line = text.substring(start, end + 1);

            if (!isPackageOrImport(line)) {
                result.append(line);
            }
            start = end + 1;
        }
        return result.toString();
    }

    // Проверяет, что строка начинается с package или import
    // (после пробелов), а за словом идёт пробельный символ
    static boolean isPackageOrImport(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) < 33) {
            i++;
        }
        return startsWithWord(line, i, "package") || startsWithWord(line, i, "import");
    }

    static boolean startsWithWord(String line, int pos, String word) {
        if (!line.startsWith(word, pos)) {
            return false;
        }
        int next = pos + word.length();
        return next < line.length() && line.charAt(next) < 33;
    }

    // Удаляет все символы с кодом < 33 в начале и в конце текста
    static String trimLowChars(String text) {
        int from = 0;
        int to = text.length();

        while (from < to && text.charAt(from) < 33) {
            from++;
        }
        while (to > from && text.charAt(to - 1) < 33) {
            to--;
        }
        return text.substring(from, to);
    }
}

