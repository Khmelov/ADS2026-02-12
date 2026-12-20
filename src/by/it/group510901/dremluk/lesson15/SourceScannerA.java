package by.it.group510901.dremluk.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class SourceScannerA {
    private static final Pattern DECLARATIONS = Pattern.compile( // Один раз создаём шаблон для строк package и import.
            "(?m)^\\h*+(?:package|import)\\h+[^\\r\\n]*+(?:\\r\\n|\\r|\\n|$)" // Ищем объявление от начала строки до её конца, захватывая перенос.
    ); // Завершаем создание шаблона.

    private static class Result { // Одна запись результата для найденного файла.
        final int size;    // Размер обработанного текста в байтах.
        final String path; // Путь к файлу относительно каталога src.

        Result(int size, String path) { // Конструктор получает размер и путь.
            this.size = size;           // Записываем переданный размер в поле объекта.
            this.path = path;           // Записываем переданный путь в поле объекта.
        } // Конец конструктора.
    } // Конец класса Result.

    public static void main(String[] args) throws IOException { // Точка входа. Необработанные ошибки ввода-вывода передаются вызывающему коду.
        Path src = Path.of(System.getProperty("user.dir"), "src"); // Добавляем src к рабочему каталогу программы.
        List<Result> results = new ArrayList<>(); // Создаём пустой список для результатов.

        try (Stream<Path> files = Files.find(src, Integer.MAX_VALUE, // Ищем файлы во всех подкаталогах src. Поток закроется автоматически.
                (path, attrs) -> attrs.isRegularFile() // Оставляем только обычные файлы.
                        && path.toString().endsWith(".java"))) { // Из них выбираем файлы с расширением .java.
            Iterator<Path> iterator = files.iterator(); // Получаем итератор по найденным путям.

            while (iterator.hasNext()) { // Повторяем, пока есть ещё файлы.
                Path file = iterator.next(); // Берём путь к очередному файлу.
                String text; // Объявляем переменную для содержимого файла.

                try { // Пробуем прочитать файл.
                    text = Files.readString(file, StandardCharsets.UTF_8); // Читаем весь файл в строку в кодировке UTF-8.
                } catch (MalformedInputException e) { // Сюда попадаем, если встретилась некорректная последовательность байтов.
                    continue; // Пропускаем этот файл и переходим к следующему.
                } // Конец обработки ошибки чтения UTF-8.

                if (text.contains("@Test") || text.contains("org.junit.Test")) { // Проверяем, есть ли в исходном тексте хотя бы одна из этих строк.
                    continue; // Пропускаем тестовый файл.
                } // Конец проверки на тестовый файл.

                text = DECLARATIONS.matcher(text).replaceAll("").trim(); // Удаляем строки package и import, затем символы с кодом меньше 33 по краям.
                int size = text.getBytes(StandardCharsets.UTF_8).length; // Кодируем очищенный текст в UTF-8 и считаем число байтов.
                results.add(new Result(size, src.relativize(file).toString())); // Получаем путь относительно src и сохраняем его вместе с размером.
            } // Конец цикла чтения файлов.
        } // Здесь автоматически закрывается поток files.

        results.sort(Comparator.comparingInt((Result result) -> result.size) // Сортируем по возрастанию размера.
                .thenComparing(result -> result.path)); // При равных размерах сравниваем пути лексикографически.

        StringBuilder output = new StringBuilder(); // Собираем весь вывод в одном буфере.
        String newline = System.lineSeparator(); // Получаем символы переноса строки для текущей операционной системы.

        for (Result result : results) { // Проходим по результатам в отсортированном порядке.
            output.append(result.size).append(' ') // Добавляем размер и пробел.
                    .append(result.path).append(newline); // Добавляем относительный путь и перенос строки.
        } // Конец формирования вывода.

        System.out.print(output); // Печатаем все строки одним вызовом.
    } // Конец метода main.
} // Конец класса SourceScannerA.