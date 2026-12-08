
package by.it.group510901.krot.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerA {

    // Вспомогательный класс для хранения информации о файле
    private static class FileInfo {

        final int size;    // Размер обработанного текста в байтах
        final String path; // Относительный путь к файлу

        // Конструктор класса
        FileInfo(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {

        // 1. Получаем путь к каталогу src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        // Преобразуем строку в объект Path
        Path srcPath = Paths.get(src);

        // Список для хранения результатов обработки файлов
        List<FileInfo> results = new ArrayList<>();

        // 2. Рекурсивно обходим каталог src и его подкаталоги
        // try-with-resources автоматически закрывает поток
        try (Stream<Path> paths = Files.walk(srcPath)) {

            paths
                    // Оставляем только пути с расширением .java
                    .filter(path -> path.toString().endsWith(".java"))

                    // Исключаем каталоги, оставляем обычные файлы
                    .filter(Files::isRegularFile)

                    // Обрабатываем каждый найденный файл
                    .forEach(path -> {
                        try {

                            // 3. Читаем содержимое файла в кодировке UTF-8
                            String text = Files.readString(
                                    path, StandardCharsets.UTF_8);

                            // Если файл содержит признаки теста,
                            // прекращаем обработку текущего файла
                            if (text.contains("@Test") ||
                                    text.contains("org.junit.Test")) {
                                return;
                            }

                            // 4. Удаляем строки package и import
                            text = removePackageAndImports(text);

                            // Удаляем символы с кодами от 0 до 32
                            // в начале и конце текста
                            text = text.trim();

                            // 5. Вычисляем размер обработанного текста
                            // Именно в байтах, а не в символах
                            int size = text.getBytes(
                                    StandardCharsets.UTF_8).length;

                            // Получаем относительный путь к файлу,
                            // отбрасывая абсолютный путь к каталогу src
                            String relativePath = path.toString()
                                    .substring(src.length());

                            // Добавляем информацию о файле в список
                            results.add(
                                    new FileInfo(size, relativePath));

                        } catch (MalformedInputException ignored) {
                            // Пропускаем файл с некорректной кодировкой
                            // и продолжаем обработку остальных файлов

                        } catch (IOException ignored) {
                            // Игнорируем другие ошибки чтения файла
                        }
                    });

        } catch (IOException ignored) {
            // Обработка ошибки при обходе каталога src
        }

        // 6. Сортируем полученные результаты
        results.sort(
                // Основной критерий — размер файла по возрастанию
                Comparator.comparingInt((FileInfo f) -> f.size)

                        // При равных размерах сравниваем пути
                        // в лексикографическом порядке
                        .thenComparing(f -> f.path)
        );

        // 7. Формируем строку для вывода всех результатов
        // StringBuilder позволяет избежать лишних конкатенаций
        StringBuilder output = new StringBuilder();

        for (FileInfo file : results) {

            output.append(file.size)  // Размер в байтах
                    .append(' ')        // Пробел-разделитель
                    .append(file.path)  // Относительный путь
                    .append(System.lineSeparator()); // Перенос строки
        }

        // Выводим все результаты одним вызовом,
        // чтобы уменьшить затраты времени на вывод
        System.out.print(output);
    }

    // Метод удаления строк package и import
    // Временная сложность: O(n),
    // где n — количество символов в исходном тексте
    private static String removePackageAndImports(String text) {

        // Создаём буфер для хранения обработанного текста
        // Заранее выделяем память под исходную длину строки
        StringBuilder result = new StringBuilder(text.length());

        int start = 0;        // Индекс начала текущей строки
        int n = text.length(); // Длина исходного текста

        // Последовательно обходим весь текст
        while (start < n) {

            // Изначально конец строки совпадает с её началом
            int end = start;

            // Ищем конец текущей строки
            // \n — перенос строки
            // \r — возврат каретки
            while (end < n &&
                    text.charAt(end) != '\n' &&
                    text.charAt(end) != '\r') {
                end++;
            }

            // Индекс начала следующей строки
            int next = end;

            // Учитываем символ возврата каретки
            if (next < n && text.charAt(next) == '\r') {
                next++;
            }

            // Учитываем символ переноса строки
            // В Windows перенос представлен двумя символами: \r\n
            if (next < n && text.charAt(next) == '\n') {
                next++;
            }

            // Индекс первого значимого символа текущей строки
            int pos = start;

            // Пропускаем начальные пробелы, табуляции
            // и другие символы с кодом меньше 33
            while (pos < end && text.charAt(pos) <= 32) {
                pos++;
            }

            // Проверяем, начинается ли строка со слова package
            // Дополнительно проверяем наличие пробельного символа
            // после ключевого слова
            boolean isPackage =
                    text.startsWith("package", pos)
                            && pos + 7 < end
                            && Character.isWhitespace(text.charAt(pos + 7));

            // Аналогично проверяем наличие ключевого слова import
            boolean isImport =
                    text.startsWith("import", pos)
                            && pos + 6 < end
                            && Character.isWhitespace(text.charAt(pos + 6));

            // Если строка не является package или import,
            // добавляем её в результирующий текст
            if (!isPackage && !isImport) {

                // Копируем строку вместе с исходным переносом
                // без создания промежуточной подстроки
                result.append(text, start, next);
            }

            // Переходим к следующей строке
            start = next;
        }

        // Возвращаем обработанный текст
        return result.toString();
    }
}
