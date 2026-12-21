package by.it.group510901.oblavatskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    record Entry(int size, String path) {}

    public static void main(String[] args) throws IOException {
        Path src = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        if (!Files.isDirectory(src)) return; // если каталог не сущ

        List<Entry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(src)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        String content = readUtf8Safe(p);
                        if (content == null) return; // если чтение не удалось - пропускаем
                        if (content.contains("@Test") || content.contains("org.junit.Test")) return;

                        String withoutHeaders = removePackageAndImports(content);
                        String trimmed = trimControlChars(withoutHeaders); // уд символы с кодом <33 в нач и конце
                        int byteSize = trimmed.getBytes(StandardCharsets.UTF_8).length;
                        String relativePath = src.relativize(p).toString(); // получаем путь

                        entries.add(new Entry(byteSize, relativePath));
                    });
        }

        entries.sort(Comparator.comparingInt(Entry::size).thenComparing(Entry::path));
        for (Entry entry : entries) {
            System.out.println(entry.size() + " " + entry.path());
        }
    }

    // игнорируем некорректные байты UTF-8 через декодер, чтобы не падать
    private static String readUtf8Safe(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path); //читает весь файл в массив байт
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();  // декодируем байты в строку и возвр
        } catch (IOException e) {
            return null; // не читается
        }
    }

    // удаляем package и import за один проход
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int pos = 0; // тек позиция
        int len = text.length();

        while (pos < len) {
            // ищем конец тек строки
            int lineEnd = text.indexOf('\n', pos);
            // Если '\n' не найден — это последняя строка, её конец = конец текста.
            if (lineEnd == -1) lineEnd = len;

            // Вырезаем тек
            String line = text.substring(pos, lineEnd);
            String leadingTrimmed = line.stripLeading(); // убирает пробелы

            if (!isDirective(leadingTrimmed, "package") && !isDirective(leadingTrimmed, "import")) {
                sb.append(line);
                if (lineEnd < len) sb.append('\n'); // Добавляем '\n', если не последняя
            }
            pos = lineEnd + 1; // переходим к след строке
        }
        return sb.toString();
    }

    // Проверяет, начинается ли строка с ключевого слова (package/import) как с отдельного слова.
    private static boolean isDirective(String line, String keyword) {
        if (!line.startsWith(keyword)) return false; // если не нач - не директива
        if (line.length() == keyword.length()) return true; // нач - директива
        char next = line.charAt(keyword.length());
        return !Character.isJavaIdentifierPart(next);
    }

    // Убирает все символы с кодом < 33 (пробелы, табы, переводы строк и т.п.) в начале и в конце.
    private static String trimControlChars(String text) {
        int left = 0;                 // левая граница
        int right = text.length();    // правая
        while (left < right && text.charAt(left) < 33) left++;
        while (right > left && text.charAt(right - 1) < 33) right--;
        return text.substring(left, right);
    }
}