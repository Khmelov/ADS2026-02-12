package by.it.group551002.sikorski.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/**
 * Общие операции для сканеров исходников (задания A, B, C).
 * Все методы только читают и преобразуют текст в памяти.
 */
final class SourceScan {

    record Source(String path, String text) {
    }

    private SourceScan() {
    }

    static Path root() {
        return Path.of(System.getProperty("user.dir"), "src");
    }

    /**
     * Читает все файлы *.java из каталога src, кроме тестов.
     * Нечитаемые файлы (в том числе с MalformedInputException) пропускаются.
     */
    static List<Source> readAll(Path root, UnaryOperator<String> cleaner) {
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
        return files.parallelStream()
                .map(path -> readOne(root, path, cleaner))
                .filter(Objects::nonNull)
                .toList();
    }

    private static Source readOne(Path root, Path path, UnaryOperator<String> cleaner) {
        String text;
        try {
            text = Files.readString(path);
        } catch (IOException e) {
            // В том числе MalformedInputException: файл не в UTF-8 - пропускаем его.
            return null;
        }
        if (isTest(text)) {
            return null;
        }
        return new Source(root.relativize(path).toString(), cleaner.apply(text));
    }

    private static boolean isTest(String text) {
        return text.contains("@" + "Test") || text.contains("org.junit." + "Test");
    }

    /**
     * Удаляет строку package и все строки import за один проход по тексту.
     */
    static String removeDirectives(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;
        while (i < length) {
            int start = i;
            int end = i;
            while (end < length && text.charAt(end) != '\n' && text.charAt(end) != '\r') {
                end++;
            }
            int next = end;
            if (next < length && text.charAt(next) == '\r') {
                next++;
            }
            if (next < length && text.charAt(next) == '\n') {
                next++;
            }

            int pos = start;
            while (pos < end && (text.charAt(pos) == ' ' || text.charAt(pos) == '\t'
                    || text.charAt(pos) == '\f')) {
                pos++;
            }
            boolean directive = startsKeyword(text, pos, end, "package")
                    || startsKeyword(text, pos, end, "import");
            if (!directive) {
                result.append(text, start, next);
            }
            i = next;
        }
        return result.toString();
    }

    private static boolean startsKeyword(String text, int pos, int end, String keyword) {
        int length = keyword.length();
        if (end - pos < length) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (text.charAt(pos + i) != keyword.charAt(i)) {
                return false;
            }
        }
        if (pos + length == end) {
            return true;
        }
        char next = text.charAt(pos + length);
        return next <= ' ' || next == ';';
    }

    /**
     * Удаляет комментарии // и /* ... *\/ за один проход.
     * Строковые, символьные литералы и текстовые блоки не изменяются.
     */
    static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < length && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < length && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;
                }
            } else if (c == '/' && i + 1 < length && text.charAt(i + 1) == '*') {
                int end = text.indexOf("*/", i + 2);
                i = (end < 0) ? length : end + 2;
            } else if (c == '"' || c == '\'') {
                int start = i;
                int end;
                if (c == '"' && text.startsWith("\"\"\"", i)) {
                    end = literalEnd(text, i + 3, "\"\"\"");
                } else {
                    end = literalEnd(text, i + 1, String.valueOf(c));
                }
                result.append(text, start, end);
                i = end;
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    private static int literalEnd(String text, int index, String delimiter) {
        int length = text.length();
        while (index < length) {
            if (text.startsWith(delimiter, index)) {
                return index + delimiter.length();
            }
            if (text.charAt(index) == '\\' && index + 1 < length) {
                index++;
            }
            index++;
        }
        return length;
    }

    /**
     * Удаляет строки, состоящие только из символов с кодом <= 32.
     * Остальные строки сохраняются вместе с переводами строк.
     */
    static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;
        while (i < length) {
            int start = i;
            int end = i;
            while (end < length && text.charAt(end) != '\n' && text.charAt(end) != '\r') {
                end++;
            }
            int next = end;
            if (next < length && text.charAt(next) == '\r') {
                next++;
            }
            if (next < length && text.charAt(next) == '\n') {
                next++;
            }
            boolean blank = true;
            for (int j = start; j < end; j++) {
                if (text.charAt(j) > 32) {
                    blank = false;
                    break;
                }
            }
            if (!blank) {
                result.append(text, start, next);
            }
            i = next;
        }
        return result.toString();
    }

    /**
     * Каждую последовательность символов с кодом < 33 заменяет одним пробелом.
     */
    static String normalizeSpaces(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int length = text.length();
        int i = 0;
        while (i < length) {
            char c = text.charAt(i);
            if (c < 33) {
                result.append(' ');
                i++;
                while (i < length && text.charAt(i) < 33) {
                    i++;
                }
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    static int utf8Length(String text) {
        return text.getBytes(StandardCharsets.UTF_8).length;
    }
}
