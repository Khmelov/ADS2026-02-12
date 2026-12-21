package by.it.group551001.kuzminich.lesson15;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    // Маленький вспомогательный класс: хранит пару "размер + путь".
    // Нужен, чтобы потом отсортировать файлы сразу по двум признакам.
    private static class Item {
        final long size;     // размер обработанного текста в байтах
        final String path;   // путь относительно каталога src

        Item(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    // throws IOException: методы чтения файлов могут "бросить" ошибку ввода-вывода,
    // мы просто пропускаем её наверх (в учебной задаче этого достаточно).
    public static void main(String[] args) throws IOException {

        // Каталог src, как в условии: <рабочая папка>/src/
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        // 1. Собираем все *.java файлы из src и всех подкаталогов.
        // Files.walk обходит дерево каталогов; Stream нужно закрывать -> try-with-resources.
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(root)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)                                   // только файлы, не папки
                    .filter(p -> p.getFileName().toString().endsWith(".java"))      // только *.java
                    .collect(Collectors.toList());
        }

        List<Item> items = new ArrayList<>();

        for (Path file : javaFiles) {
            // 2. Читаем файл, игнорируя ошибки кодировки (MalformedInputException не возникнет).
            String text = readIgnoringErrors(file);

            // 3. Тесты пропускаем. Проверяем ИСХОДНЫЙ текст (до удаления импортов!),
            // иначе строка "import org.junit.Test;" уже была бы удалена.
            // Замечание: этот самый файл содержит такие строки в литералах,
            // поэтому SourceScannerA.java сам себя исключит из результата. Так и должно быть.
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            // 4. Удаляем package и import за один проход, затем обрезаем края.
            // trim() удаляет все символы с кодом <= 32 (т.е. < 33) в начале и в конце.
            String cleaned = removePackageAndImports(text).trim();

            // 5. Размер в БАЙТАХ (а не в символах!) — считаем в UTF-8.
            long size = cleaned.getBytes(StandardCharsets.UTF_8).length;

            // Относительный путь от src, например "pkg/Main.java"
            String relative = root.relativize(file).toString();
            items.add(new Item(size, relative));
        }

        // 6. Сортировка: сначала по размеру, при равенстве — по пути (лексикографически).
        items.sort(Comparator
                .comparingLong((Item i) -> i.size)
                .thenComparing(i -> i.path));

        // 7. Вывод: по одному файлу в строке.
        for (Item item : items) {
            System.out.println(item.size + " " + item.path);
        }
    }

    // Чтение файла в строку с ИГНОРИРОВАНИЕМ ошибок кодировки.
    // Только чтение — на диск ничего не пишем.
    private static String readIgnoringErrors(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);  // читаем сырые байты
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)       // битые байты — просто пропускаем
                .onUnmappableCharacter(CodingErrorAction.IGNORE); // непредставимые символы — тоже
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // Удаляет строки, начинающиеся (после пробелов) со слов package или import.
    // Сложность O(n): каждый символ текста просматривается константное число раз.
    // Окончания строк (\n или \r\n) сохраняются, чтобы не менять размер в байтах.
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;

        while (lineStart < n) {
            // Ищем конец текущей строки (включая символ '\n')
            int nl = text.indexOf('\n', lineStart);
            int lineEnd = (nl == -1) ? n : nl + 1;

            // Пропускаем пробелы/табуляции в начале строки
            int i = lineStart;
            while (i < lineEnd && text.charAt(i) <= ' ') {
                i++;
            }

            // Если строка начинается с package/import — не копируем её
            if (!(startsWithWord(text, i, lineEnd, "package")
                    || startsWithWord(text, i, lineEnd, "import"))) {
                sb.append(text, lineStart, lineEnd);
            }
            lineStart = lineEnd;
        }
        return sb.toString();
    }

    // Проверяет, что с позиции pos идёт слово word, а сразу за ним пробельный символ
    // (чтобы не удалить, например, строку "important = 5;")
    private static boolean startsWithWord(String text, int pos, int end, String word) {
        int after = pos + word.length();
        return text.startsWith(word, pos)
                && after < end
                && text.charAt(after) <= ' ';
    }
}