
package by.it.group510901.krot.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerB {

    // Класс для хранения информации об обработанном файле
    private static class FileInfo {

        final int size;    // Размер текста в байтах
        final String path; // Относительный путь к файлу

        FileInfo(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {

        // 1. Получаем путь к каталогу src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);

        // Список результатов обработки файлов
        List<FileInfo> results = new ArrayList<>();

        // 2. Рекурсивно обходим каталог src
        try (Stream<Path> paths = Files.walk(srcPath)) {

            paths
                    // Оставляем только Java-файлы
                    .filter(path -> path.toString().endsWith(".java"))

                    // Исключаем каталоги
                    .filter(Files::isRegularFile)

                    .forEach(path -> {
                        try {

                            // Читаем содержимое файла в кодировке UTF-8
                            String text = Files.readString(
                                    path, StandardCharsets.UTF_8);

                            // Исключаем тестовые файлы
                            if (text.contains("@Test") ||
                                    text.contains("org.junit.Test")) {
                                return;
                            }

                            // 3. Удаляем package и import
                            text = removePackageAndImports(text);

                            // 4. Удаляем все комментарии
                            text = removeComments(text);

                            // 5. Удаляем крайние символы с кодом меньше 33
                            text = text.trim();

                            // 6. Удаляем пустые строки
                            text = removeEmptyLines(text);

                            // 7. Вычисляем размер текста в байтах
                            int size = text.getBytes(
                                    StandardCharsets.UTF_8).length;

                            // Получаем относительный путь от src
                            String relativePath = srcPath
                                    .relativize(path).toString();

                            // Сохраняем результат
                            results.add(
                                    new FileInfo(size, relativePath));

                        } catch (MalformedInputException ignored) {
                            // Пропускаем файл с некорректной кодировкой

                        } catch (IOException ignored) {
                            // Пропускаем файл при ошибке чтения
                        }
                    });

        } catch (IOException ignored) {
            // Ошибка при обходе каталога
        }

        // 8. Сортируем сначала по размеру, затем по пути
        results.sort(
                Comparator.comparingInt((FileInfo f) -> f.size)
                        .thenComparing(f -> f.path)
        );

        // 9. Формируем общий результат для вывода
        StringBuilder output = new StringBuilder();

        for (FileInfo file : results) {
            output.append(file.size)
                    .append(' ')
                    .append(file.path)
                    .append(System.lineSeparator());
        }

        // Выводим результат одним вызовом
        System.out.print(output);
    }

    // Удаление строк package и import за O(n)
    private static String removePackageAndImports(String text) {

        StringBuilder result = new StringBuilder(text.length());

        int start = 0;
        int n = text.length();

        while (start < n) {

            int end = start;

            // Находим конец текущей строки
            while (end < n &&
                    text.charAt(end) != '\n' &&
                    text.charAt(end) != '\r') {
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

            // Пропускаем начальные пробельные символы
            int pos = start;

            while (pos < end && text.charAt(pos) <= 32) {
                pos++;
            }

            // Проверяем наличие ключевого слова package
            boolean isPackage =
                    text.startsWith("package", pos)
                            && pos + 7 < end
                            && Character.isWhitespace(text.charAt(pos + 7));

            // Проверяем наличие ключевого слова import
            boolean isImport =
                    text.startsWith("import", pos)
                            && pos + 6 < end
                            && Character.isWhitespace(text.charAt(pos + 6));

            // Сохраняем только нужные строки
            if (!isPackage && !isImport) {
                result.append(text, start, next);
            }

            // Переходим к следующей строке
            start = next;
        }

        return result.toString();
    }

    // Удаление комментариев за O(n)
    private static String removeComments(String text) {

        StringBuilder result = new StringBuilder(text.length());

        int n = text.length();
        int i = 0;

        // Последовательно обходим символы текста
        while (i < n) {

            char current = text.charAt(i);

            // Проверяем начало строкового блока Java
            if (text.startsWith("\"\"\"", i)) {

                result.append("\"\"\"");
                i += 3;

                // Сохраняем содержимое текстового блока
                while (i < n) {

                    // Проверяем конец текстового блока
                    if (text.startsWith("\"\"\"", i)) {
                        result.append("\"\"\"");
                        i += 3;
                        break;
                    }

                    char c = text.charAt(i++);
                    result.append(c);

                    // Сохраняем экранированный символ
                    if (c == '\\' && i < n) {
                        result.append(text.charAt(i++));
                    }
                }
            }

            // Проверяем начало строкового или символьного литерала
            else if (current == '"' || current == '\'') {

                char quote = current;

                result.append(current);
                i++;

                // Копируем литерал без удаления его содержимого
                while (i < n) {

                    char c = text.charAt(i++);
                    result.append(c);

                    // Обрабатываем экранированные символы
                    if (c == '\\' && i < n) {
                        result.append(text.charAt(i++));
                    }

                    // Проверяем закрывающую кавычку
                    else if (c == quote) {
                        break;
                    }
                }
            }

            // Проверяем начало однострочного комментария
            else if (current == '/' &&
                    i + 1 < n &&
                    text.charAt(i + 1) == '/') {

                // Пропускаем два символа //
                i += 2;

                // Пропускаем всё до конца строки
                while (i < n &&
                        text.charAt(i) != '\n' &&
                        text.charAt(i) != '\r') {
                    i++;
                }
            }

            // Проверяем начало многострочного комментария
            else if (current == '/' &&
                    i + 1 < n &&
                    text.charAt(i + 1) == '*') {

                // Пропускаем начало комментария
                i += 2;

                // Ищем закрывающую последовательность */
                while (i < n) {

                    if (i + 1 < n &&
                            text.charAt(i) == '*' &&
                            text.charAt(i + 1) == '/') {

                        // Пропускаем конец комментария
                        i += 2;
                        break;
                    }

                    i++;
                }
            }

            // Обычный символ программы
            else {

                // Сохраняем символ
                result.append(current);
                i++;
            }
        }

        return result.toString();
    }

    // Удаление пустых строк за O(n)
    private static String removeEmptyLines(String text) {

        StringBuilder result = new StringBuilder(text.length());

        int start = 0;
        int n = text.length();

        while (start < n) {

            int end = start;

            // Признак наличия значимых символов в строке
            boolean hasContent = false;

            // Просматриваем текущую строку
            while (end < n &&
                    text.charAt(end) != '\n' &&
                    text.charAt(end) != '\r') {

                // Проверяем, является ли символ значимым
                if (text.charAt(end) > 32) {
                    hasContent = true;
                }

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

            // Сохраняем только непустые строки
            if (hasContent) {
                result.append(text, start, next);
            }

            // Переходим к следующей строке
            start = next;
        }

        return result.toString();
    }
}

