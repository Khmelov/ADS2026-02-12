package by.it.group510901.oblavatskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    static class Entry {
        final int size;
        final String path;

        Entry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) throws IOException {
        Path src = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        if (!Files.isDirectory(src)) return;

        List<Entry> entries = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(src)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        String text = readUtf8Safe(p);
                        if (text == null) return;
                        if (text.contains("@Test") || text.contains("org.junit.Test")) return;

                        String noPkgImp = removePackageAndImports(text);
                        String noComments = removeComments(noPkgImp);
                        String trimmed = trimControlChars(noComments);
                        String noEmptyLines = removeEmptyLines(trimmed);

                        int byteSize = noEmptyLines.getBytes(StandardCharsets.UTF_8).length;
                        String relativePath = src.relativize(p).toString();
                        entries.add(new Entry(byteSize, relativePath));
                    });
        }

        entries.sort(Comparator.comparingInt((Entry e) -> e.size)
                .thenComparing(e -> e.path));

        for (Entry entry : entries) {
            System.out.println(entry.size + " " + entry.path);
        }
    }

    // Игнорируем некорректные байты UTF-8, чтобы не падать на MalformedInputException
    private static String readUtf8Safe(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    // Удаляем package и import за один проход — O(n)
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int pos = 0;
        int len = text.length();

        while (pos < len) {
            // ищем конец тек строки
            int lineEnd = text.indexOf('\n', pos);
            // Если '\n' не найден — это последняя строка, её конец = конец текста.
            if (lineEnd == -1) lineEnd = len;

            // Вырезаем тек
            String line = text.substring(pos, lineEnd);
            String leadingTrimmed = line.stripLeading(); // убирает пробелы

            if (!isDirective(leadingTrimmed, "package") && !isDirective(leadingTrimmed, "import")) {
                sb.append(line);
                if (lineEnd < len) sb.append('\n'); // Добавляем '\n', если не последняя
            }
            pos = lineEnd + 1; // переходим к след строке
        }
        return sb.toString();
    }

    private static boolean isDirective(String line, String keyword) {
        if (!line.startsWith(keyword)) return false;
        if (line.length() == keyword.length()) return true;
        char next = line.charAt(keyword.length());
        return !Character.isJavaIdentifierPart(next);
    }

    // Удаляем однострочные и многострочные комментарии за один проход — O(n)
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        // Флаги текущего состояния.
        boolean inString = false;        // внутри "..." (строковый литерал)
        boolean inChar = false;          // внутри '...' (символьный литерал)
        boolean inLineComment = false;   // внутри //-комментария до конца строки
        boolean inBlockComment = false;  // внутри /* ... */ блочного комментария

        while (i < len) {
            char c = text.charAt(i);
            // Следующий символ (или '\0', если дошли до конца) — нужен для проверки "//", "/*", "*/", escape.
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            if (inLineComment) {
                // Внутри //-комментария: игнорируем всё до '\n'.
                if (c == '\n') {
                    inLineComment = false;
                    // Перевод строки сохраняем — иначе строки склеятся.
                    sb.append(c);
                }
                i++;
            } else if (inBlockComment) {
                // Внутри /* ... */: ищем закрывающую последовательность "*/".
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i += 2;  // пропускаем оба символа "*/"
                } else {
                    i++;     // всё остальное внутри блока игнорируем
                }
            } else if (inString) {
                // Внутри строкового литерала: копируем как есть.
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    // Escape-последовательность: копируем и следующий символ тоже
                    // (например \" не должно закрывать строку).
                    sb.append(next);
                    i += 2;
                } else {
                    // Обычный символ: если это '"' — строка закрылась.
                    if (c == '"') inString = false;
                    i++;
                }
            } else if (inChar) {
                // Внутри символьного литерала — аналогично строке.
                sb.append(c);
                if (c == '\\' && i + 1 < len) {
                    sb.append(next);
                    i += 2;
                } else {
                    if (c == '\'') inChar = false;
                    i++;
                }
            } else {
                // Обычный код: проверяем начало комментария.
                if (c == '/' && next == '/') {
                    inLineComment = true;
                    i += 2;  // пропускаем "//"
                } else if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i += 2;  // пропускаем "/*"
                } else {
                    // Открывающая кавычка переводит в состояние строки/символа.
                    if (c == '"') inString = true;
                    else if (c == '\'') inChar = true;
                    // Символ кода копируем.
                    sb.append(c);
                    i++;
                }
            }
        }
        return sb.toString();
    }

    // Убирает символы с кодом < 33 в начале и конце текста.
    private static String trimControlChars(String text) {
        int left = 0;
        int right = text.length();
        // Сдвигаем left, пока символ «управляющий» (< 33: пробел=32, \t=9, \n=10, \r=13).
        while (left < right && text.charAt(left) < 33) left++;
        // Сдвигаем right влево, пока символ перед ним «управляющий».
        while (right > left && text.charAt(right - 1) < 33) right--;
        return text.substring(left, right);
    }

    // Удаляет пустые строки: строки, где нет ни одного символа с кодом > 32.
    // O(n): проходим по тексту один раз, на каждую строку — ещё один проход по её символам,
    // суммарно все символы просматриваются дважды, т.е. O(2n) = O(n).
    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int pos = 0;
        int len = text.length();
        boolean firstLine = true;  // флаг, чтобы не ставить '\n' перед первой строкой

        while (pos < len) {
            int lineEnd = text.indexOf('\n', pos);
            if (lineEnd == -1) lineEnd = len;

            // Проверяем, есть ли в строке [pos, lineEnd) хоть один «значимый» символ.
            boolean hasContent = false;
            for (int k = pos; k < lineEnd; k++) {
                if (text.charAt(k) > 32) {  // > 32 — не пробел/таб/перевод строки
                    hasContent = true;
                    break;
                }
            }

            if (hasContent) {
                // Между непустыми строками ставим '\n' (кроме первой).
                if (!firstLine) sb.append('\n');
                // Копируем строку как есть (со всеми внутренними отступами).
                sb.append(text, pos, lineEnd);
                firstLine = false;
            }
            // Переходим к следующей строке.
            pos = lineEnd + 1;
        }
        return sb.toString();
    }
}