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

public class SourceScannerB {

    public static void main(String[] args) throws IOException {

        // Формируем путь к папке src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);

        // Список результатов обработки
        List<FileInfo> results = new ArrayList<>();

        List<Path> javaFiles;

        // Рекурсивно обходим папку src
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    // Оставляем только обычные файлы
                    .filter(Files::isRegularFile)
                    // Отбираем файлы с расширением .java
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        // Обрабатываем каждый Java-файл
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

            // Удаляем однострочные и многострочные комментарии
            processed = removeComments(processed);

            // Удаляем символы с кодом меньше 33 по краям
            processed = stripLowChars(processed);

            // Удаляем пустые строки
            processed = removeEmptyLines(processed);

            // Вычисляем размер обработанного текста в байтах
            int sizeInBytes = processed.getBytes(StandardCharsets.UTF_8).length;

            // Получаем относительный путь файла
            String relPath = srcPath.relativize(file).toString();

            // Сохраняем размер и путь
            results.add(new FileInfo(relPath, sizeInBytes));
        }

        // Сортируем по размеру, при равенстве — по пути
        results.sort(Comparator
                .comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.path));

        // Выводим результаты
        for (FileInfo fi : results) {
            System.out.println(fi.size + " " + fi.path);
        }
    }

    // Метод удаления строк package и import
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        // Обрабатываем текст построчно
        while (i < n) {

            // Находим конец текущей строки
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            // Получаем строку и убираем пробелы для проверки
            String line = text.substring(i, lineEnd);
            String trimmed = line.trim();

            // Проверяем, начинается ли строка с package или import
            boolean skip = trimmed.startsWith("package")
                    || trimmed.startsWith("import");

            // Сохраняем все остальные строки
            if (!skip) {
                sb.append(line);
                if (lineEnd < n) sb.append('\n');
            }

            // Переходим к следующей строке
            i = lineEnd + 1;
        }

        return sb.toString();
    }

    // Метод удаления комментариев
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        // Посимвольно обходим текст
        while (i < n) {
            char c = text.charAt(i);

            // Проверяем возможное начало комментария
            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);

                // Обработка однострочного комментария //
                if (next == '/') {

                    // Находим конец строки
                    int end = text.indexOf('\n', i);
                    if (end == -1) end = n;

                    // Пропускаем содержимое комментария
                    i = end;
                    continue;
                }

                // Обработка многострочного комментария
                if (next == '*') {

                    // Ищем закрывающую последовательность */
                    int end = text.indexOf("*/", i + 2);

                    // Если комментарий не закрыт,
                    // пропускаем оставшийся текст
                    if (end == -1) {
                        i = n;
                    } else {
                        // Переходим за конец комментария
                        i = end + 2;
                    }
                    continue;
                }
            }

            // Обработка строковых литералов в двойных кавычках
            // Чтобы не удалить символы комментариев внутри строки
            if (c == '"') {
                sb.append(c);
                i++;

                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);

                    // Сохраняем экранированные символы
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }

                    i++;

                    // Выходим при закрывающей кавычке
                    if (sc == '"') break;
                }
                continue;
            }

            // Обработка символьных литералов в одинарных кавычках
            if (c == '\'') {
                sb.append(c);
                i++;

                while (i < n) {
                    char sc = text.charAt(i);
                    sb.append(sc);

                    // Сохраняем экранированные символы
                    if (sc == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i + 1));
                        i += 2;
                        continue;
                    }

                    i++;

                    // Выходим при закрывающей кавычке
                    if (sc == '\'') break;
                }
                continue;
            }

            // Сохраняем обычный символ
            sb.append(c);
            i++;
        }

        return sb.toString();
    }

    // Удаление символов с кодом меньше 33 по краям текста
    private static String stripLowChars(String text) {
        int start = 0;
        int end = text.length();

        // Сдвигаем начало текста
        while (start < end && text.charAt(start) < 33) start++;

        // Сдвигаем конец текста
        while (end > start && text.charAt(end - 1) < 33) end--;

        // Возвращаем очищенный текст
        return text.substring(start, end);
    }

    // Метод удаления пустых строк
    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();

        // Обрабатываем текст построчно
        while (i < n) {

            // Находим конец текущей строки
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            // Получаем текущую строку
            String line = text.substring(i, lineEnd);

            // Сохраняем только непустые строки
            if (!line.trim().isEmpty()) {
                sb.append(line);
                if (lineEnd < n) sb.append('\n');
            }

            // Переходим к следующей строке
            i = lineEnd + 1;
        }

        // Удаляем последний перенос строки, если он остался
        if (sb.length() > 0 && sb.charAt(sb.length() - 1) == '\n') {
            sb.setLength(sb.length() - 1);
        }

        return sb.toString();
    }

    // Вспомогательный класс для хранения информации о файле
    private static class FileInfo {
        final String path; // Относительный путь
        final int size;    // Размер в байтах

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}