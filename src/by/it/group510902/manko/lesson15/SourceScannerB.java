package by.it.group510902.manko.lesson15;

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
 * Задача B.
 *
 * Отличия от A:
 *  - удаляются все комментарии //, /* *​/ и text blocks """...""" за O(n);
 *  - удаляются пустые строки (включая строки из одних пробелов).
 *
 * Всё остальное (строгое чтение, фильтр тестов, package/import, обрезка <33,
 * сортировка и формат вывода) — как в A.
 */
public class SourceScannerB {

    // Корень src
    private static final String SRC = System.getProperty("user.dir")
            + java.io.File.separator + "src" + java.io.File.separator;

    public static void main(String[] args) throws IOException {
        Path srcPath = Paths.get(SRC);

        // путь, размер текста в байтах UTF-8
        List<Map.Entry<Path, Integer>> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            String text = readStrict(p);

                            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Шаг 1: убрать package и import.
                            String s = removePackageAndImports(text);
                            // Шаг 2: убрать все комментарии (включая т-блоки).
                            s = removeComments(s);
                            // Шаг 3: обрезать <33 в начале и конце.
                            s = stripLowChars(s);
                            // Шаг 4: убрать пустые строки.
                            s = removeEmptyLines(s);

                            int size = s.getBytes(StandardCharsets.UTF_8).length;
                            results.add(new AbstractMap.SimpleEntry<>(p, size));
                        } catch (MalformedInputException e) {
                            // пропускаем — как тест
                        } catch (IOException e) {
                            // пропускаем — как тест
                        }
                    });
        }

        results.sort((a, b) -> {
            int cmp = Integer.compare(a.getValue(), b.getValue());
            if (cmp != 0) return cmp;
            return relative(srcPath, a.getKey()).compareTo(relative(srcPath, b.getKey()));
        });

        StringBuilder out = new StringBuilder();
        for (Map.Entry<Path, Integer> e : results) {
            out.append(e.getValue()).append(' ')
                    .append(relative(srcPath, e.getKey())).append('\n');
        }
        System.out.print(out);
    }

    /** Строгое чтение UTF-8 */
    private static String readStrict(Path p) throws IOException {
        byte[] raw = Files.readAllBytes(p);
        CharsetDecoder dec = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return dec.decode(ByteBuffer.wrap(raw)).toString();
        } catch (CharacterCodingException e) {
            if (e instanceof MalformedInputException mie) throw mie;
            throw new IOException(e);
        }
    }

    /** Удаление package/import */
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd < 0) lineEnd = n;
            String line = text.substring(i, lineEnd).trim();
            if (!(line.startsWith("package ") || line.startsWith("import "))) {
                sb.append(text, i, lineEnd);
                if (lineEnd < n) sb.append('\n');
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    /**
     * Удаление комментариев за один проход — O(n) от длины текста.
     *
     * Состояния (флаги):
     *   inLine   — внутри //-комментария (до конца строки);
     *   inBlock  — внутри /✶ ... ✶/ (до закрывающего ✶/);
     *   inString — внутри обычной строки "...";
     *   inChar   — внутри символьного литерала '...'
     */
    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int i = 0, n = s.length();
        boolean inLine = false, inBlock = false, inString = false, inChar = false;

        while (i < n) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';

            // --- внутри //-комментария ---
            // Копируем только переход строки
            if (inLine) {
                if (c == '\n') { inLine = false; sb.append(c); }
                i++; continue;
            }
            // --- внутри /✶ ... ✶/ ---
            // Ищем закрывающий ✶/ и выходим из состояния. Ничего не копируем.
            if (inBlock) {
                if (c == '*' && next == '/') { inBlock = false; i += 2; }
                else i++;
                continue;
            }
            // --- внутри обычной строки "..." ---
            if (inString) {
                sb.append(c);
                // Экранированный символ: \\" не закрывает строку.
                if (c == '\\' && i + 1 < n) { sb.append(next); i += 2; continue; }
                // Настоящая закрывающая кавычка.
                if (c == '"') inString = false;
                i++; continue;
            }
            // --- внутри символьного литерала '...' ---
            if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) { sb.append(next); i += 2; continue; }
                if (c == '\'') inChar = false;
                i++; continue;
            }

            // --- ОБЫЧНЫЙ РЕЖИМ ---

            // Text block """...""".
            // Проверяем ДО обычной строки: иначе первые две кавычки из """ были бы
            // прочитаны как открывающая+закрывающая пустая строка, а третья — как
            // открывающая "нормальная" строка, и парсер ушёл бы в неверное состояние.
            // Внутри т-блока копируем всё подряд (включая // и /✶ — они не комментарии),
            // пока не встретим закрывающие """.
            if (c == '"' && next == '"' && i + 2 < n && s.charAt(i + 2) == '"') {
                sb.append("\"\"\"");
                i += 3;
                while (i < n) {
                    if (s.charAt(i) == '"' && i + 2 < n
                            && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                        sb.append("\"\"\"");
                        i += 3;
                        break;
                    }
                    sb.append(s.charAt(i));
                    i++;
                }
                continue;
            }

            // Начало //-комментария.
            if (c == '/' && next == '/') { inLine = true; i += 2; continue; }
            // Начало /✶-комментария.
            if (c == '/' && next == '*') { inBlock = true; i += 2; continue; }
            // Открывающая "обычной" строки.
            if (c == '"')  { inString = true; sb.append(c); i++; continue; }
            // Открывающая символьного литерала.
            if (c == '\'') { inChar = true;   sb.append(c); i++; continue; }

            // Всё остальное — просто копируем.
            sb.append(c); i++;
        }
        return sb.toString();
    }

    /** Обрезка <33 в начале и конце  */
    private static String stripLowChars(String s) {
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    /**
     * Удаление пустых строк.
     */
    private static String removeEmptyLines(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int i = 0, n = s.length();
        boolean first = true;
        while (i < n) {
            int lineEnd = s.indexOf('\n', i);
            if (lineEnd < 0) lineEnd = n;
            String line = s.substring(i, lineEnd);
            if (!line.trim().isEmpty()) {
                if (!first) sb.append('\n');   // разделитель только между строками
                sb.append(line);
                first = false;
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    /** Относительный путь */
    private static String relative(Path base, Path file) {
        return base.relativize(file).toString();
    }
}