package by.it.group510901.filimonova.lesson01.lesson15;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
// ищет похожие Java-файлы
// после очистки текста сравнивает файлы
// выводит пути к тем, которые отличаются не более чем на 9 вставок, удалений или замен символов.

public class SourceScannerC {

    private static final int MAX_EDITS = 9;


    public static void main(String[] args) throws IOException {
        Path src = Path.of(System.getProperty("user.dir"), "src");
        List<Source> sources = new ArrayList<>();

        // Files.walk обходит src вместе со всеми вложенными каталогами.
        try (Stream<Path> paths = Files.walk(src)) { //выдаёт пути к файлам и папкам на всех уровнях вложенности
            Iterator<Path> javaFiles = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java")) //оставляют обычные файлы с расширением .java
                    .iterator();

            while (javaFiles.hasNext()) {
                Path path = javaFiles.next();
                String text;
                try {
                    text = Files.readString(path, StandardCharsets.UTF_8); //читает файл целиком
                } catch (MalformedInputException ignored) {
                    // Пропускаем файл с некорректными байтами UTF-8 и продолжаем обход.
                    continue;
                }

                // Ищем признаки теста в исходном тексте до удаления комментариев.
                if (text.contains("@Test") || text.contains("org.junit.Test")) { //ищет оба признака тестов в исходном тексте
                    continue;
                }

                String relativePath = src.relativize(path).toString(); //убирает из пути начальную часть до папки src включительно
                String normalized = normalizeSpaces(cleanSource(text));
                sources.add(new Source(relativePath, normalized));
            }
        }

        printCopies(sources);
    }

    private static String cleanSource(String text) {
        StringBuilder result = new StringBuilder(text.length());
        // Индекс начала строки, пока в ней только отступ. Значение -1 означает, что в строке есть содержимое.
        int indentationStart = 0;

        for (int i = 0; i < text.length(); ) {
            char symbol = text.charAt(i);

            if (symbol == '"' || symbol == '\'') {
                // Литерал переносим целиком: знаки комментария внутри него являются текстом.
                int end = literalEnd(text, i);
                result.append(text, i, end);
                indentationStart = -1;
                i = end;
            } else if (startsComment(text, i)) {
                int end = commentEnd(text, i);
                // В задачах B и C комментарий пропускаем целиком.
                i = end;
            } else if (startsWord(text, i, "package") || startsWord(text, i, "import")) {
                // Убираем объявление пакета или импорт, включая многострочную запись.
                i = skipDeclaration(text, i, result, indentationStart);
            } else {
                result.append(symbol);
                if (isLineBreak(symbol)) {
                    indentationStart = result.length();
                } else if (symbol >= 33) {
                    indentationStart = -1;
                }
                i++;
            }
        }

        return result.toString();
    }

    private static boolean startsWord(String text, int start, String word) {
        int end = start + word.length();
        return text.startsWith(word, start)
                && (start == 0 || !Character.isJavaIdentifierPart(text.codePointBefore(start)))
                && (end == text.length() || !Character.isJavaIdentifierPart(text.codePointAt(end)));
    }

    private static int skipDeclaration(
            String text, int start, StringBuilder result, int indentationStart) {
        int end = start;
        while (end < text.length() && text.charAt(end) != ';') {
            // Точка с запятой внутри комментария не завершает объявление.
            end = startsComment(text, end) ? commentEnd(text, end) : end + 1;
        }
        if (end == text.length()) {
            return end;
        }
        end++;

        if (indentationStart == -1) {
            return end;
        }

        int lineEnd = end;
        while (lineEnd < text.length() && isHorizontalSpace(text.charAt(lineEnd))) {
            lineEnd++;
        }
        if (text.startsWith("//", lineEnd)) {
            lineEnd = commentEnd(text, lineEnd);
        }
        if (lineEnd == text.length() || isLineBreak(text.charAt(lineEnd))) {
            // Для объявления на отдельной строке убираем весь отступ и перевод строки.
            result.setLength(indentationStart);
            return afterLineBreak(text, lineEnd);
        }

        return end;
    }

    private static boolean startsComment(String text, int start) {
        return text.startsWith("//", start) || text.startsWith("/*", start);
    }

    private static int commentEnd(String text, int start) {
        int end = start + 2;
        if (text.charAt(start + 1) == '/') {
            while (end < text.length() && !isLineBreak(text.charAt(end))) {
                end++;
            }
            return end;
        }

        int closing = text.indexOf("*/", end);
        return closing == -1 ? text.length() : closing + 2;
    }

    private static int literalEnd(String text, int start) {
        char quote = text.charAt(start);
        boolean textBlock = text.startsWith("\"\"\"", start);
        int index = start + (textBlock ? 3 : 1);

        while (index < text.length()) {
            if (text.charAt(index) == '\\') {
                // После обратной косой черты кавычка может быть частью литерала.
                index += 2;
            } else if (textBlock && text.startsWith("\"\"\"", index)) {
                return index + 3;
            } else if (!textBlock && text.charAt(index) == quote) {
                return index + 1;
            } else {
                index++;
            }
        }
        return text.length();
    }

    private static boolean isLineBreak(char symbol) {
        return symbol == '\n' || symbol == '\r';
    }

    private static boolean isHorizontalSpace(char symbol) {
        return symbol < 33 && !isLineBreak(symbol);
    }

    private static int afterLineBreak(String text, int end) {
        if (text.startsWith("\r\n", end)) {
            return end + 2;
        }
        return end < text.length() ? end + 1 : end;
    }

    private static String normalizeSpaces(String text) {
        StringBuilder result = new StringBuilder(text.length());
        boolean inSpace = false;

        for (int i = 0; i < text.length(); i++) {
            char symbol = text.charAt(i);
            if (symbol < 33) {
                // В серию из пробелов, табуляций и переводов строк пишем один пробел.
                if (!inSpace) {
                    result.append(' ');
                }
                inSpace = true;
            } else {
                result.append(symbol);
                inSpace = false;
            }
        }

        return result.toString().trim();
    }

    private static void printCopies(List<Source> sources) {
        sources.sort(Comparator.comparing(source -> source.path));
        List<Source> byLength = new ArrayList<>(sources);
        byLength.sort(Comparator.comparingInt(source -> source.text.length));

        if (byLength.isEmpty()) {
            return;
        }

        int maxLength = byLength.get(byLength.size() - 1).text.length;
        // Две строки таблицы выделяем один раз и переиспользуем при сравнении пар.
        int[] firstRow = new int[maxLength + 1];
        int[] secondRow = new int[maxLength + 1];

        for (int i = 0; i < byLength.size(); i++) {
            Source first = byLength.get(i);
            for (int j = i + 1; j < byLength.size(); j++) {
                Source second = byLength.get(j);
                if (second.text.length - first.text.length > MAX_EDITS) {
                    break;
                }

                // Одну пару проверяем один раз и добавляем совпадение в обе стороны.
                if (isCopy(first.text, second.text, firstRow, secondRow)) {
                    first.copies.add(second.path);
                    second.copies.add(first.path);
                }
            }
        }

        for (Source source : sources) {
            if (!source.copies.isEmpty()) {
                System.out.println(source.path);
                source.copies.sort(Comparator.naturalOrder());
                for (String copy : source.copies) {
                    System.out.println(copy);
                }
            }
        }
    }

    private static boolean isCopy(int[] first, int[] second, int[] previous, int[] current) {
        // Общие начало и конец можно убрать без изменения расстояния.
        int startOffset = 0;
        while (startOffset < first.length && first[startOffset] == second[startOffset]) {
            startOffset++;
        }
        int firstEnd = first.length;
        int secondEnd = second.length;
        while (firstEnd > startOffset && first[firstEnd - 1] == second[secondEnd - 1]) {
            firstEnd--;
            secondEnd--;
        }
        int rows = firstEnd - startOffset;
        int columns = secondEnd - startOffset;
        if (rows == 0) {
            return columns <= MAX_EDITS;
        }

        int initialEnd = Math.min(columns, MAX_EDITS);
        for (int j = 0; j <= initialEnd; j++) {
            previous[j] = j;
        }
        if (initialEnd < columns) {
            previous[initialEnd + 1] = MAX_EDITS + 1;
        }

        for (int i = 1; i <= rows; i++) {
            // Вне полосы |i - j| <= 9 разница длин префиксов уже требует 10 правок.
            int start = Math.max(1, i - MAX_EDITS);
            int end = Math.min(columns, i + MAX_EDITS);
            current[start - 1] = start == 1 ? i : MAX_EDITS + 1;
            int rowMin = current[start - 1];

            for (int j = start; j <= end; j++) {
                int delete = previous[j] + 1;
                int insert = current[j - 1] + 1;
                int replace = previous[j - 1]
                        + (first[startOffset + i - 1] == second[startOffset + j - 1] ? 0 : 1);
                current[j] = Math.min(delete, Math.min(insert, replace));
                rowMin = Math.min(rowMin, current[j]);
            }

            if (rowMin > MAX_EDITS) {
                return false;
            }
            if (end < columns) {
                // Значение за краем полосы закрывает доступ к старым данным массива.
                current[end + 1] = MAX_EDITS + 1;
            }

            int[] saved = previous;
            previous = current;
            current = saved;
        }

        return previous[columns] <= MAX_EDITS;
    }

    private static final class Source {
        private final String path;
        private final int[] text;
        private final List<String> copies = new ArrayList<>();

        private Source(String path, String text) {
            this.path = path;
            // Один элемент массива соответствует одной кодовой точке Юникода.
            this.text = text.codePoints().toArray();
        }
    }
}
