package by.it.group510901.kaleeva.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

public class SourceScannerC {

    // Максимальное допустимое расстояние между копиями
    // По условию количество правок должно быть меньше 10
    private static final int LIMIT = 9;

    // Класс для хранения информации о файле
    private static class FileInfo {

        final String path; // Относительный путь
        final String text; // Обработанный текст

        // Список путей к найденным копиям
        final List<String> copies = new ArrayList<>();

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) {

        // 1. Получаем путь к каталогу src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);

        // Список обработанных файлов
        List<FileInfo> files = new ArrayList<>();

        // 2. Рекурсивно обходим каталог src
        try (Stream<Path> paths = Files.walk(srcPath)) {

            paths
                    // Оставляем только Java-файлы
                    .filter(path -> path.toString().endsWith(".java"))

                    // Исключаем каталоги
                    .filter(Files::isRegularFile)

                    .forEach(path -> {
                        try {

                            // Читаем содержимое файла
                            String text = Files.readString(
                                    path, StandardCharsets.UTF_8);

                            // Исключаем тестовые файлы
                            if (text.contains("@Test") ||
                                    text.contains("org.junit.Test")) {
                                return;
                            }

                            // 3. Удаляем package и import
                            text = removePackageAndImports(text);

                            // 4. Удаляем комментарии
                            text = removeComments(text);

                            // 5. Заменяем последовательности
                            // символов с кодом меньше 33 одним пробелом
                            text = normalizeWhitespace(text);

                            // 6. Удаляем крайние пробелы
                            text = text.trim();

                            // Получаем относительный путь
                            String relativePath = srcPath
                                    .relativize(path).toString();

                            // Сохраняем обработанный файл
                            files.add(
                                    new FileInfo(relativePath, text));

                        } catch (MalformedInputException ignored) {
                            // Пропускаем файл с некорректной кодировкой

                        } catch (IOException ignored) {
                            // Пропускаем файл при ошибке чтения
                        }
                    });

        } catch (IOException ignored) {
            // Ошибка при обходе каталога
        }

        // 7. Сортируем файлы лексикографически по пути
        files.sort(Comparator.comparing(f -> f.path));

        // Создаём дополнительный список для поиска копий
        List<FileInfo> byLength = new ArrayList<>(files);

        // Сортируем его по длине обработанного текста
        // Это позволит быстро исключать неподходящие файлы
        byLength.sort(
                Comparator.comparingInt(f -> f.text.length()));

        // 8. Сравниваем файлы между собой
        for (int i = 0; i < byLength.size(); i++) {

            FileInfo first = byLength.get(i);

            // Начинаем с i + 1, чтобы не сравнивать
            // файл с самим собой и не повторять сравнения
            for (int j = i + 1; j < byLength.size(); j++) {

                FileInfo second = byLength.get(j);

                // Проверяем разницу длин текстов
                int difference = second.text.length()
                        - first.text.length();

                // Если разница больше допустимого расстояния,
                // прекращаем внутренний цикл
                // Все следующие тексты будут ещё длиннее
                if (difference > LIMIT) {
                    break;
                }

                // Проверяем, являются ли файлы копиями
                if (areCopies(first.text, second.text)) {

                    // Сохраняем связь в обе стороны
                    first.copies.add(second.path);
                    second.copies.add(first.path);
                }
            }
        }

        // 9. Формируем результат для вывода
        StringBuilder output = new StringBuilder();

        for (FileInfo file : files) {

            // Пропускаем файлы, у которых нет копий
            if (file.copies.isEmpty()) {
                continue;
            }

            // Сортируем пути к копиям
            Collections.sort(file.copies);

            // Выводим путь исходного файла
            output.append(file.path)
                    .append(System.lineSeparator());

            // Выводим пути ко всем его копиям
            for (String copy : file.copies) {
                output.append(copy)
                        .append(System.lineSeparator());
            }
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

            // Проверяем ключевое слово package
            boolean isPackage =
                    text.startsWith("package", pos)
                            && pos + 7 < end
                            && Character.isWhitespace(text.charAt(pos + 7));

            // Проверяем ключевое слово import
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

        int i = 0;
        int n = text.length();

        while (i < n) {

            char current = text.charAt(i);

            // Проверяем начало текстового блока Java
            if (text.startsWith("\"\"\"", i)) {

                result.append("\"\"\"");
                i += 3;

                // Сохраняем содержимое текстового блока
                while (i < n) {

                    // Проверяем закрывающие кавычки
                    if (text.startsWith("\"\"\"", i)) {
                        result.append("\"\"\"");
                        i += 3;
                        break;
                    }


                    char c = text.charAt(i++);
                    result.append(c);

                    // Сохраняем экранированные символы
                    if (c == '\\' && i < n) {
                        result.append(text.charAt(i++));
                    }
                }
            }

            // Проверяем строковые и символьные литералы
            else if (current == '"' || current == '\'') {

                char quote = current;

                result.append(current);
                i++;

                // Копируем содержимое литерала
                while (i < n) {

                    char c = text.charAt(i++);
                    result.append(c);

                    // Обрабатываем экранирование
                    if (c == '\\' && i < n) {
                        result.append(text.charAt(i++));
                    }

                    // Проверяем конец литерала
                    else if (c == quote) {
                        break;
                    }
                }
            }

            // Однострочный комментарий
            else if (current == '/' &&
                    i + 1 < n &&
                    text.charAt(i + 1) == '/') {

                i += 2;

                // Пропускаем символы до конца строки
                while (i < n &&
                        text.charAt(i) != '\n' &&
                        text.charAt(i) != '\r') {
                    i++;
                }
            }

            // Многострочный комментарий
            else if (current == '/' &&
                    i + 1 < n &&
                    text.charAt(i + 1) == '*') {

                i += 2;

                // Ищем конец комментария
                while (i < n) {

                    if (i + 1 < n &&
                            text.charAt(i) == '*' &&
                            text.charAt(i + 1) == '/') {

                        i += 2;
                        break;
                    }

                    i++;
                }
            }

            // Обычный символ исходного кода
            else {
                result.append(current);
                i++;
            }
        }

        return result.toString();
    }

    // Замена последовательностей пробельных символов
    // одним обычным пробелом за O(n)
    private static String normalizeWhitespace(String text) {

        StringBuilder result = new StringBuilder(text.length());

        // Показывает, был ли предыдущий символ пробельным
        boolean previousWhitespace = false;

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            // Проверяем код символа
            if (c < 33) {

                // Добавляем пробел только один раз
                // для всей последовательности
                if (!previousWhitespace) {
                    result.append(' ');
                }

                previousWhitespace = true;

            } else {

                // Сохраняем обычный символ
                result.append(c);

                previousWhitespace = false;
            }
        }

        return result.toString();
    }

    // Проверка, являются ли два текста копиями
    private static boolean areCopies(String first, String second) {

        // Разница длин является нижней границей расстояния
        if (Math.abs(first.length() - second.length()) > LIMIT) {
            return false;
        }

        // Полностью одинаковые тексты имеют расстояние 0
        if (first.equals(second)) {
            return true;
        }

        // Вычисляем ограниченное расстояние Левенштейна
        return levenshtein(first, second, LIMIT) <= LIMIT;
    }

    // Оптимизированный алгоритм Левенштейна
    // Если расстояние превышает limit,
    // достаточно вернуть limit + 1
    private static int levenshtein(
            String first, String second, int limit) {

        int start = 0;

        int endFirst = first.length();
        int endSecond = second.length();

        // Убираем одинаковое начало двух строк
        while (start < endFirst &&
                start < endSecond &&
                first.charAt(start) == second.charAt(start)) {
            start++;
        }

        // Убираем одинаковый конец двух строк
        while (endFirst > start &&
                endSecond > start &&
                first.charAt(endFirst - 1) ==
                        second.charAt(endSecond - 1)) {

            endFirst--;
            endSecond--;
        }

        // Длины оставшихся частей строк
        int n = endFirst - start;
        int m = endSecond - start;

        // Если одна строка пустая,
        // расстояние равно длине другой строки
        if (n == 0 || m == 0) {
            return Math.max(n, m);
        }

        // Проверяем разницу длин
        if (Math.abs(n - m) > limit) {
            return limit + 1;
        }

        // Значение, обозначающее превышение лимита
        int infinity = limit + 1;

        // Храним только две строки матрицы
        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];

        // Изначально все ячейки находятся вне допустимой полосы
        Arrays.fill(previous, infinity);
        Arrays.fill(current, infinity);

        // Заполняем начальную строку матрицы
        for (int j = 0; j <= Math.min(m, limit); j++) {
            previous[j] = j;
        }

        // Последовательно обрабатываем символы первой строки
        for (int i = 1; i <= n; i++) {

            // Определяем границы допустимой полосы
            int from = Math.max(1, i - limit);
            int to = Math.min(m, i + limit);

            // Значение первого столбца
            current[0] = Math.min(i, infinity);

            // Устанавливаем левую границу полосы
            if (from > 1) {
                current[from - 1] = infinity;
            }

            // Минимальное значение в текущей строке
            int rowMin = current[0];

            // Вычисляем только необходимые ячейки
            for (int j = from; j <= to; j++) {

                // Если символы одинаковые, замена не нужна
                int cost =
                        first.charAt(start + i - 1) ==
                                second.charAt(start + j - 1)
                                ? 0 : 1;

                // Стоимость удаления символа
                int deletion = previous[j] + 1;

                // Стоимость вставки символа
                int insertion = current[j - 1] + 1;

                // Стоимость замены символа
                int substitution = previous[j - 1] + cost;

                // Выбираем операцию с минимальной стоимостью
                current[j] = Math.min(
                        infinity,
                        Math.min(
                                Math.min(deletion, insertion),
                                substitution));

                // Обновляем минимум текущей строки
                rowMin = Math.min(rowMin, current[j]);
            }

            // Устанавливаем правую границу полосы
            if (to < m) {
                current[to + 1] = infinity;
            }

            // Если все значения превышают лимит,
            // продолжать вычисления нет смысла
            if (rowMin > limit) {
                return infinity;
            }

            // Меняем массивы местами
            // Текущая строка становится предыдущей
            int[] temp = previous;
            previous = current;
            current = temp;
        }

        // Последняя ячейка содержит итоговое расстояние
        // либо значение превышения лимита
        return previous[m];
    }
}
