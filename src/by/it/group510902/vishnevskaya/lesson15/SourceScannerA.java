package by.it.group510902.vishnevskaya.lesson15;

import java.io.File;
import java.io.IOException;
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

    public static void main(String[] args) throws IOException {

        // Формируем путь к папке src текущего проекта
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);

        // Список результатов обработки файлов
        List<FileInfo> results = new ArrayList<>();

        List<Path> javaFiles;

        // Рекурсивно обходим папку src и все её подпапки
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    // Оставляем только обычные файлы
                    .filter(Files::isRegularFile)
                    // Оставляем только файлы Java
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        // Обрабатываем каждый найденный Java-файл
        for (Path file : javaFiles) {
            String content;

            try {
                // Читаем содержимое файла в кодировке UTF-8
                byte[] bytes = Files.readAllBytes(file);
                content = new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                // Пропускаем файл при ошибке чтения
                continue;
            }

            // Исключаем файлы с тестами
            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                continue;
            }

            // Удаляем строки package и import
            String processed = removePackageAndImports(content);

            // Удаляем символы с кодом меньше 33 по краям текста
            processed = stripLowChars(processed);

            // Вычисляем размер обработанного текста в байтах
            int sizeInBytes = processed.getBytes(StandardCharsets.UTF_8).length;

            // Получаем относительный путь файла от папки src
            String relPath = srcPath.relativize(file).toString();

            // Сохраняем путь и размер файла
            results.add(new FileInfo(relPath, sizeInBytes));
        }

        // Сортируем по размеру, при равенстве — по пути
        results.sort(Comparator
                .comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.path));

        // Выводим размер и путь каждого файла
        for (FileInfo fi : results) {
            System.out.println(fi.size + " " + fi.path);
        }
    }

    // Метод удаления строк package и import
    private static String removePackageAndImports(String text) {

        // Объект для формирования обработанного текста
        StringBuilder sb = new StringBuilder(text.length());

        int i = 0;
        int n = text.length();

        // Последовательно обрабатываем каждую строку
        while (i < n) {

            // Находим конец текущей строки
            int lineEnd = text.indexOf('\n', i);

            // Если переноса строки нет, берём конец текста
            if (lineEnd == -1) lineEnd = n;

            // Получаем текущую строку
            String line = text.substring(i, lineEnd);

            // Убираем пробелы по краям для проверки
            String trimmed = line.trim();

            // Проверяем, нужно ли пропустить строку
            boolean skip = trimmed.startsWith("package")
                    || trimmed.startsWith("import");

            // Добавляем строку, если она не package и не import
            if (!skip) {
                sb.append(line);

                // Сохраняем перенос строки
                if (lineEnd < n) sb.append('\n');
            }

            // Переходим к следующей строке
            i = lineEnd + 1;
        }

        return sb.toString();
    }

    // Метод удаления символов с кодом меньше 33
    // в начале и конце текста
    private static String stripLowChars(String text) {

        int start = 0;
        int end = text.length();

        // Сдвигаем начало до первого значимого символа
        while (start < end && text.charAt(start) < 33) start++;

        // Сдвигаем конец до последнего значимого символа
        while (end > start && text.charAt(end - 1) < 33) end--;

        // Возвращаем очищенный текст
        return text.substring(start, end);
    }

    // Вспомогательный класс для хранения информации о файле
    private static class FileInfo {

        final String path; // Относительный путь
        final int size;    // Размер в байтах

        // Конструктор класса
        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}