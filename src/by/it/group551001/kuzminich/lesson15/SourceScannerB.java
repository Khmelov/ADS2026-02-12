package by.it.group551001.kuzminich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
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

    // Пара "размер + путь", чтобы сортировать по двум признакам сразу.
    private static class Item {
        final long size;
        final String path;

        Item(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) throws IOException {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        // 1. Ищем все *.java в src и подкаталогах (только чтение).
        List<Path> javaFiles;
        try (Stream<Path> stream = Files.walk(root)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<Item> items = new ArrayList<>();

        for (Path file : javaFiles) {
            // 2. Читаем файл, не падая на MalformedInputException.
            String text = readSafely(file);

            // 3. Тесты пропускаем. Проверка идёт по ИСХОДНОМУ тексту.
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            // 4. Удаляем комментарии (за один проход, O(n)).
            String noComments = removeComments(text);

            // 5. Удаляем package, import и пустые строки (за один проход, O(n)).
            String cleaned = removePackageImportsAndBlankLines(noComments);

            // 6. Удаляем символы с кодом < 33 в начале и конце.
            cleaned = cleaned.trim();

            // 7. Размер считаем в БАЙТАХ, кодировка UTF-8 указана явно.
            long size = cleaned.getBytes(StandardCharsets.UTF_8).length;
            items.add(new Item(size, root.relativize(file).toString()));
        }

        // 8. Сортировка: сначала размер, при равенстве - путь.
        items.sort(Comparator
                .comparingLong((Item i) -> i.size)
                .thenComparing(i -> i.path));

        // 9. Вывод: "размер путь", по одному файлу в строке.
        for (Item item : items) {
            System.out.println(item.size + " " + item.path);
        }
    }

    // Чтение файла как UTF-8 без исключений.
    // Битые байты пропускаются, файл не теряется целиком.
    private static String readSafely(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // Возможные "режимы" автомата при разборе кода.
    private enum State { CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, CHAR, TEXT_BLOCK }

    // Удаление комментариев за O(n): каждый символ обрабатывается один раз.
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        State state = State.CODE;
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case CODE:
                    if (c == '/' && next == '/') {          // начало // комментария
                        state = State.LINE_COMMENT;
                        i += 2;
                    } else if (c == '/' && next == '*') {   // начало /* комментария
                        state = State.BLOCK_COMMENT;
                        i += 2;
                    } else if (c == '"') {
                        if (text.startsWith("\"\"\"", i)) { // текстовый блок """
                            state = State.TEXT_BLOCK;
                            sb.append("\"\"\"");
                            i += 3;
                        } else {                            // обычная строка
                            state = State.STRING;
                            sb.append(c);
                            i++;
                        }
                    } else if (c == '\'') {                 // символьный литерал
                        state = State.CHAR;
                        sb.append(c);
                        i++;
                    } else {
                        sb.append(c);
                        i++;
                    }
                    break;

                case LINE_COMMENT:
                    // Комментарий кончается в конце строки; перевод строки сохраняем.
                    if (c == '\n' || c == '\r') {
                        state = State.CODE;
                        sb.append(c);
                    }
                    i++;
                    break;

                case BLOCK_COMMENT:
                    // Всё внутри /* ... */ выбрасываем.
                    if (c == '*' && next == '/') {
                        state = State.CODE;
                        i += 2;
                    } else {
                        i++;
                    }
                    break;

                case STRING:
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {           // экранирование: \" не конец строки
                        sb.append(next);
                        i += 2;
                    } else {
                        if (c == '"' || c == '\n') {        // конец строки
                            state = State.CODE;
                        }
                        i++;
                    }
                    break;

                case CHAR:
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) {
                        sb.append(next);
                        i += 2;
                    } else {
                        if (c == '\'' || c == '\n') {
                            state = State.CODE;
                        }
                        i++;
                    }
                    break;

                case TEXT_BLOCK:
                    if (c == '\\' && i + 1 < n) {
                        sb.append(c).append(next);
                        i += 2;
                    } else if (text.startsWith("\"\"\"", i)) {
                        sb.append("\"\"\"");
                        state = State.CODE;
                        i += 3;
                    } else {
                        sb.append(c);
                        i++;
                    }
                    break;
            }
        }
        return sb.toString();
    }

    // Один проход по строкам: пропускаем строки package/import и пустые строки.
    // Пустая строка - та, где все символы имеют код < 33 (пробелы, табы и т.п.).
    private static String removePackageImportsAndBlankLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;

        while (lineStart < n) {
            int nl = text.indexOf('\n', lineStart);
            int lineEnd = (nl == -1) ? n : nl + 1;   // конец строки включая '\n'

            // Первый значащий символ строки (код >= 33)
            int i = lineStart;
            while (i < lineEnd && text.charAt(i) <= ' ') {
                i++;
            }

            boolean blank = (i == lineEnd);
            boolean service = !blank
                    && (startsWithWord(text, i, lineEnd, "package")
                    || startsWithWord(text, i, lineEnd, "import"));

            if (!blank && !service) {
                sb.append(text, lineStart, lineEnd);
            }
            lineStart = lineEnd;
        }
        return sb.toString();
    }

    // Слово word стоит на позиции pos и сразу за ним пробельный символ
    // (чтобы не удалить, например, строку "important = 5;").
    private static boolean startsWithWord(String text, int pos, int end, String word) {
        int after = pos + word.length();
        return text.startsWith(word, pos)
                && after < end
                && text.charAt(after) <= ' ';
    }
}