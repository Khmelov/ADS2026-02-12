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
// делает то же, что а, но дополнительно удаляет комментарии и пустые строки.
public class SourceScannerB {

    public static void main(String[] args) throws IOException {
        Path src = Path.of(System.getProperty("user.dir"), "src");
        List<Source> sources = new ArrayList<>();

        // Files.walk обходит src вместе со всеми вложенными каталогами.
        try (Stream<Path> paths = Files.walk(src)) {
            Iterator<Path> javaFiles = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".java"))
                    .iterator();

            while (javaFiles.hasNext()) {
                Path path = javaFiles.next();
                String text;
                try {
                    text = Files.readString(path, StandardCharsets.UTF_8);
                } catch (MalformedInputException ignored) {
                    // Пропускаем файл с некорректными байтами UTF-8 и продолжаем обход.
                    continue;
                }

                // Ищем признаки теста в исходном тексте до удаления комментариев.
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    continue;
                }

                String relativePath = src.relativize(path).toString();
                String cleaned = trimEdges(cleanSource(text));
                cleaned = removeEmptyLines(cleaned);
                // Кириллица и другие символы могут занимать несколько байтов.
                int size = cleaned.getBytes(StandardCharsets.UTF_8).length;
                sources.add(new Source(relativePath, size));
            }
        }

        // Второй компаратор применяется только при равных размерах.
        sources.sort(Comparator.comparingInt((Source source) -> source.size)
                .thenComparing(source -> source.path));

        for (Source source : sources) {
            System.out.println(source.size + " " + source.path);
        }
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

    private static String trimEdges(String text) {
        int start = 0;
        int end = text.length();

        // Сдвигаем две границы и копируем итоговый фрагмент один раз.
        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }
        return text.substring(start, end);
    }

    private static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int lineStart = 0;

        while (lineStart < text.length()) {
            int lineEnd = lineStart;
            boolean hasContent = false;
            while (lineEnd < text.length() && !isLineBreak(text.charAt(lineEnd))) {
                if (text.charAt(lineEnd) >= 33) {
                    hasContent = true;
                }
                lineEnd++;
            }

            int nextLine = afterLineBreak(text, lineEnd);
            // Сохраняем непустую строку вместе с её исходным разделителем.
            if (hasContent) {
                result.append(text, lineStart, nextLine);
            }
            lineStart = nextLine;
        }

        return result.toString();
    }

    private static final class Source {
        private final String path;
        private final int size;

        private Source(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}
