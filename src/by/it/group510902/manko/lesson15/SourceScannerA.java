package by.it.group510902.manko.lesson15;

// Импорты: ввод-вывод, работа с кодировками, файловая система, коллекции, стримы.
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Задача A.
 *
 * Что делает программа:
 *  1) Обходит все *.java в <user.dir>/src и подкаталогах.
 *  2) Пропускает файлы-тесты (содержащие "@Test" или "org.junit.Test")
 *     — ровно так же, как это делает тест в lazyWalk().
 *  3) Пропускает файлы с битой кодировкой UTF-8
 *     — ровно так же, как это делает тест (Files.readString бросает IOException,
 *       файл не попадает в samples, и мы его тоже не должны выводить).
 *  4) В каждом тексте удаляет строки package/import и обрезает символы <33
 *     в начале и конце.
 *  5) Считает размер получившегося текста в байтах UTF-8.
 *  6) Печатает "размер путь" по одной строке, сортируя по размеру,
 *     а при равенстве — лексикографически по относительному пути.
 */
public class SourceScannerA {

    // Корень src: <user.dir>/src/
    private static final String SRC = System.getProperty("user.dir")
            + java.io.File.separator + "src" + java.io.File.separator;

    public static void main(String[] args) throws IOException {
        Path srcPath = Paths.get(SRC);

        // Ппуть к файлу, размер обработанного текста в байтах UTF-8
        List<Map.Entry<Path, Integer>> results = new ArrayList<>();

        // рекурсивный обход каталога
        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk
                    // Оставляем только регулярные файлы с расширением .java
                    .filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            // строгое чтение UTF-8
                            String text = readStrict(p);

                            // исключаем "@Test" и "org.junit.Test"
                            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Шаг 1 задания: убрать строку package и все import.
                            String cleaned = removePackageAndImports(text);
                            // Шаг 2 задания: обрезать <33 в начале и конце.
                            cleaned = stripLowChars(cleaned);

                            // Размер считаем в БАЙТАХ UTF-8
                            int size = cleaned.getBytes(StandardCharsets.UTF_8).length;

                            results.add(new AbstractMap.SimpleEntry<>(p, size));
                        } catch (MalformedInputException e) {
                            // Битая кодировка — ПРОПУСКАЕМ файл (как тест).
                            // Ничего не делаем: файл просто не попадает в results.
                        } catch (IOException e) {
                            // Прочие ошибки чтения (файл удалён, нет прав и т.п.)
                            // — тоже пропускаем, как это делает тест.
                        }
                    });
        }

        //  1) по размеру (возрастание),
        //  2) при равенстве — лексикографически по относительному пути.
        // Comparator сравнивает Integer как примитивы через Integer.compare
        // (без boxing внутри, это быстрее).
        results.sort((a, b) -> {
            int cmp = Integer.compare(a.getValue(), b.getValue());
            if (cmp != 0) return cmp;
            return relative(srcPath, a.getKey()).compareTo(relative(srcPath, b.getKey()));
        });

        // Собираем вывод
        StringBuilder out = new StringBuilder();
        for (Map.Entry<Path, Integer> e : results) {
            out.append(e.getValue()).append(' ')
                    .append(relative(srcPath, e.getKey())).append('\n');
        }
        System.out.print(out);
    }

    /**
     * Строгое чтение UTF-8.
     *
     * Почему не Files.readString / Files.lines:
     *   они бросают MalformedInputException на битом UTF-8, но мы хотим
     *   именно контролировать это поведение. new String(bytes, UTF_8)
     *   НЕ бросает — заменяет битые байты на \uFFFD, а это неправильно:
     *   такой файл попадёт в вывод, хотя тест его ожидает пропущенным.
     *
     * Поэтому используем CharsetDecoder с CodingErrorAction.REPORT:
     *   - REPORT — бросить исключение (наш выбор, чтобы ПРОПУСТИТЬ файл);
     *   - REPLACE — заменить на \uFFFD (не наш выбор, см. выше);
     *   - IGNORE — молча выкинуть битый байт (тоже не наш выбор).
     */
    private static String readStrict(Path p) throws IOException {
        byte[] raw = Files.readAllBytes(p);

        CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);

        try {
            // decode(ByteBuffer) — превращает байты в CharBuffer.
            // На некорректной последовательности бросает CharacterCodingException,
            // конкретный подкласс — MalformedInputException.
            return dec.decode(ByteBuffer.wrap(raw)).toString();
        } catch (CharacterCodingException e) {
            // Пробрасываем именно MalformedInputException, чтобы вызывающий
            // catch поймал его отдельно от прочих IOException.
            if (e instanceof MalformedInputException mie) throw mie;
            throw new IOException(e);
        }
    }

    /**
     * Удаляет строки, начинающиеся с "package " или "import "
     */
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();

        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd < 0) lineEnd = n;   // последняя строка без \n

            // trim() убирает пробельные символы
            String line = text.substring(i, lineEnd).trim();

            if (!(line.startsWith("package ") || line.startsWith("import "))) {
                // Копируем строку как была
                sb.append(text, i, lineEnd);
                // Возвращаем '\n', если он был
                if (lineEnd < n) sb.append('\n');
            }
            // +1 — перепрыгиваем через '\n'.
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    /**
     * Обрезает символы с кодом <33
     */
    private static String stripLowChars(String s) {
        int start = 0, end = s.length();
        // Идём слева, пока символ <33.
        while (start < end && s.charAt(start) < 33) start++;
        // Идём справа (end исключающий), пока предыдущий символ <33.
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    /**
     * Относительный путь от src.
     */
    private static String relative(Path base, Path file) {
        return base.relativize(file).toString();
    }
}