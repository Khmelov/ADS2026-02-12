package by.it.group510901.dremluk.lesson15; // Пакет, в котором находится класс.

import java.io.IOException;                      // Ошибка ввода-вывода при чтении файла или обходе каталога.
import java.nio.charset.MalformedInputException; // Ошибка при чтении некорректной последовательности байтов.
import java.nio.charset.StandardCharsets;         // Готовые константы кодировок, например UTF-8.
import java.nio.file.Files;                      // Методы для обхода каталогов и чтения файлов.
import java.nio.file.Path;                       // Тип для хранения пути к файлу или каталогу.
import java.util.ArrayList;                      // Список, который растёт при добавлении элементов.
import java.util.Comparator;                     // Правила сравнения элементов при сортировке.
import java.util.Iterator;                       // Позволяет получать элементы по одному.
import java.util.List;                           // Интерфейс списка.
import java.util.regex.Pattern;                  // Класс для работы с регулярными выражениями.
import java.util.stream.Stream;                  // Поток найденных путей.

public class SourceScannerB { // Объявляем класс программы.
    private static final Pattern BLANK_LINES = // Храним один готовый шаблон для поиска пустых строк.
            Pattern.compile("(?m)^\\h*+(?:\\r\\n|\\r|\\n)"); // От начала строки ищем пробелы или табуляции и перенос строки.

    private static class Result { // Результат обработки одного файла.
        final int size;    // Размер очищенного текста в байтах.
        final String path; // Путь к файлу относительно каталога src.

        Result(int size, String path) { // Конструктор получает размер и путь.
            this.size = size;           // Сохраняем размер в поле объекта.
            this.path = path;           // Сохраняем путь в поле объекта.
        } // Конец конструктора.
    } // Конец класса Result.

    public static void main(String[] args) throws IOException { // Точка входа. Другие ошибки ввода-вывода передаются вызывающему коду.
        Path src = Path.of(System.getProperty("user.dir"), "src"); // Получаем путь к папке src в рабочем каталоге.
        List<Result> results = new ArrayList<>(); // Создаём список для результатов.

        try (Stream<Path> files = Files.walk(src)) { // Обходим src и все его подкаталоги. Поток закроется автоматически.
            Iterator<Path> iterator = files.iterator(); // Получаем итератор по найденным путям.

            while (iterator.hasNext()) { // Повторяем, пока есть ещё пути.
                Path file = iterator.next(); // Берём очередной путь.
                if (!file.toString().endsWith(".java") || !Files.isRegularFile(file)) { // Проверяем расширение и тип файла.
                    continue; // Пропускаем каталоги и файлы, которые не подходят.
                } // Конец проверки пути.

                String text; // Объявляем переменную для содержимого файла.
                try { // Пробуем прочитать файл.
                    text = Files.readString(file, StandardCharsets.UTF_8); // Читаем весь файл как текст в UTF-8.
                } catch (MalformedInputException e) { // Перехватываем ошибку, если в файле обнаружены некорректные для UTF-8 байты.
                    continue; // Переходим к следующему файлу.
                } // Конец обработки ошибки кодировки.

                if (text.contains("@Test") || text.contains("org.junit.Test")) { // Ищем в исходном тексте один из признаков теста.
                    continue; // Пропускаем тестовый файл.
                } // Конец проверки на тестовый файл.

                text = removeDeclarationsAndComments(text).trim(); // Удаляем package, import, комментарии и символы с кодом меньше 33 по краям.
                text = BLANK_LINES.matcher(text).replaceAll(""); // Удаляем пустые строки и строки только с горизонтальными пробельными символами.

                int size = text.getBytes(StandardCharsets.UTF_8).length; // Считаем, сколько байтов занимает очищенный текст в UTF-8.
                results.add(new Result(size, src.relativize(file).toString())); // Сохраняем размер и путь относительно src.
            } // Конец цикла по файлам.
        } // Здесь поток files автоматически закрывается.

        results.sort(Comparator.comparingInt((Result result) -> result.size) // Сортируем по возрастанию размера.
                .thenComparing(result -> result.path)); // При равных размерах сортируем пути лексикографически.

        for (Result result : results) { // Проходим по отсортированным результатам.
            System.out.println(result.size + " " + result.path); // Печатаем размер, пробел и путь на одной строке.
        } // Конец цикла вывода.
    } // Конец метода main.

    private static String removeDeclarationsAndComments(String text) { // Удаляем объявления пакета, импорты и комментарии.
        StringBuilder result = new StringBuilder(text.length()); // Создаём буфер для текста, который нужно сохранить.
        boolean startOfLine = true; // Сначала находимся в начале первой строки.
        int i = 0; // Индекс текущего символа.

        while (i < text.length()) { // Двигаемся вперёд до конца текста.
            char c = text.charAt(i); // Получаем текущий символ.

            if (startOfLine) { // В начале строки проверяем, есть ли здесь package или import.
                int start = i; // Запоминаем, откуда начинается отступ.
                while (i < text.length() && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) { // Ищем первый символ после пробелов и табуляций.
                    i++; // Пропускаем один символ отступа.
                } // Конец поиска отступа.

                if (startsWithKeyword(text, i, "package") // Проверяем, начинается ли строка с package.
                        || startsWithKeyword(text, i, "import")) { // Или начинается ли она с import.
                    i = endOfLine(text, i); // Доходим до переноса строки, пропуская объявление.
                    if (i < text.length() && text.charAt(i) == '\r') { // Проверяем, есть ли символ возврата каретки.
                        i++; // Пропускаем \r.
                    } // Конец проверки на \r.
                    if (i < text.length() && text.charAt(i) == '\n') { // Проверяем, есть ли символ новой строки.
                        i++; // Пропускаем \n. Вместе с предыдущей проверкой это обрабатывает и Windows-перенос \r\n.
                    } // Конец проверки на \n.
                    continue; // Переходим к следующей строке, не копируя объявление.
                } // Конец проверки на package и import.

                result.append(text, start, i); // Сохраняем отступ для обычной строки.
                startOfLine = false; // Отмечаем, что проверка начала этой строки уже выполнена.
                continue; // Начинаем следующую итерацию с актуального индекса i.
            } // Конец обработки начала строки.

            if (text.startsWith("//", i)) { // Нашли начало однострочного комментария.
                i = endOfLine(text, i + 2); // Пропускаем комментарий. Сам перенос обработается на следующей итерации.
            } else if (text.startsWith("/*", i)) { // Нашли начало блочного комментария.
                int end = text.indexOf("*/", i + 2); // Ищем закрывающий маркер после открывающего.
                i = end == -1 ? text.length() : end + 2; // Переходим за закрывающий маркер или в конец текста, если его нет.
            } else if (c == '"' || c == '\'') { // Нашли начало строки, символьного литерала или текстового блока.
                String delimiter = text.startsWith("\"\"\"", i) ? "\"\"\"" : String.valueOf(c); // Выбираем закрывающий разделитель из одной или трёх кавычек.
                int start = i; // Запоминаем позицию открывающей кавычки.
                i += delimiter.length(); // Переходим за открывающий разделитель.

                while (i < text.length() && !text.startsWith(delimiter, i)) { // Ищем закрывающий разделитель.
                    if (text.charAt(i) == '\\' && i + 1 < text.length()) { // Обратная косая черта означает, что следующий символ экранирован.
                        i++; // Переходим на экранированный символ, чтобы пропустить его следующим шагом.
                    } // Конец проверки экранирования.
                    i++; // Переходим к следующему символу.
                } // Конец поиска закрывающего разделителя.

                if (i < text.length()) { // Если нашли закрывающий разделитель до конца текста.
                    i += delimiter.length(); // Переходим за него, чтобы при копировании сохранить и закрывающие кавычки.
                } // Конец проверки закрывающего разделителя.
                result.append(text, start, i); // Копируем литерал целиком, сохраняя внутри него даже // и /*.
            } else { // Обрабатываем обычный символ.
                result.append(c); // Копируем символ в результат.
                startOfLine = c == '\n' || c == '\r'; // Если символ является переносом, со следующего символа проверяем начало строки.
                i++; // Переходим к следующему символу.
            } // Конец выбора способа обработки символа.
        } // Конец прохода по тексту.

        return result.toString(); // Превращаем накопленный текст в обычную строку и возвращаем её.
    } // Конец метода removeDeclarationsAndComments.

    private static boolean startsWithKeyword(String text, int start, String keyword) { // Проверяем наличие ключевого слова с указанной позиции.
        int end = start + keyword.length(); // Вычисляем позицию сразу после предполагаемого ключевого слова.
        return end < text.length() && text.startsWith(keyword, start) // Проверяем, что слово совпадает и после него есть ещё символ.
                && Character.isWhitespace(text.charAt(end)); // Требуем пробельный символ после слова, чтобы, например, importFile не считался импортом.
    } // Конец метода startsWithKeyword.

    private static int endOfLine(String text, int i) { // Ищем конец строки, начиная с указанного индекса.
        while (i < text.length() && text.charAt(i) != '\n' && text.charAt(i) != '\r') { // Идём до переноса строки или конца текста.
            i++; // Переходим к следующему символу.
        } // Конец поиска.
        return i; // Возвращаем индекс переноса строки или длину текста, если переноса больше нет.
    } // Конец метода endOfLine.
} // Конец класса SourceScannerB.