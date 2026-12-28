package by.it.group551002.mazin.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class FileInfo {
        final String path;
        final int size;

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Paths.get(src);

        List<FileInfo> result = new ArrayList<>();

        // Обходим все файлы в src и подкаталогах
        try (Stream<Path> files = Files.walk(root)) {

            files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {

                        try {
                            // Читаем файл с игнорированием ошибок UTF-8
                            byte[] bytes = Files.readAllBytes(path);

                            String text = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(CodingErrorAction.IGNORE)
                                    .onUnmappableCharacter(CodingErrorAction.IGNORE)
                                    .decode(ByteBuffer.wrap(bytes))
                                    .toString();

                            // Пропускаем тестовые файлы
                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Удаляем package и import
                            text = removePackageAndImports(text);

                            // Удаляем символы с кодом < 33 по краям
                            text = trimText(text);

                            // Вычисляем размер в байтах UTF-8
                            int size = text.getBytes(StandardCharsets.UTF_8).length;

                            // Получаем относительный путь
                            String relativePath = root.relativize(path).toString();

                            result.add(new FileInfo(relativePath, size));

                        } catch (IOException e) {
                            // Игнорируем ошибки чтения отдельного файла
                        }
                    });

        }

        // Сортируем по размеру, затем по пути
        result.sort(Comparator.comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.path));

        // Выводим результат
        for (FileInfo file : result) {
            System.out.println(file.size + " " + file.path);
        }
    }

    // Удаляет строки package и import за O(n)
    private static String removePackageAndImports(String text) {

        int n = text.length();
        StringBuilder result = new StringBuilder(n);

        int pos = 0;

        while (pos < n) {

            int end = pos;

            // Ищем конец строки
            while (end < n
                    && text.charAt(end) != '\n'
                    && text.charAt(end) != '\r') {
                end++;
            }

            // Определяем начало следующей строки
            int next = end;

            if (next < n && text.charAt(next) == '\r') {
                next++;
            }

            if (next < n && text.charAt(next) == '\n') {
                next++;
            }

            // Пропускаем пробелы и табуляции в начале строки
            int first = pos;

            while (first < end && text.charAt(first) <= ' ') {
                first++;
            }

            // Проверяем package и import
            boolean isPackage = startsWithWord(text, first, end, "package");
            boolean isImport = startsWithWord(text, first, end, "import");

            // Сохраняем остальные строки
            if (!isPackage && !isImport) {
                result.append(text, pos, next);
            }

            pos = next;
        }

        return result.toString();
    }

    // Проверяет, начинается ли строка с заданного слова
    private static boolean startsWithWord(
            String text, int start, int end, String word) {

        int wordLength = word.length();

        if (start + wordLength > end) {
            return false;
        }

        if (!text.startsWith(word, start)) {
            return false;
        }

        return start + wordLength == end
                || Character.isWhitespace(text.charAt(start + wordLength));
    }

    // Удаляет символы с кодом < 33 по краям текста
    private static String trimText(String text) {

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
}
