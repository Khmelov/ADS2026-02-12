package by.it.group510902.karcheuski.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.*;

public class SourceScannerB {

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Paths.get(src);
        List<FileInfo> results = new ArrayList<>();

        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) {
                    try {
                        processFile(file, srcPath, results);
                    } catch (IOException e) {
                        // игнорируем ошибки чтения отдельного файла
                    }
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exc) {
                return FileVisitResult.CONTINUE;
            }
        });

        results.sort((a, b) -> {
            if (a.size != b.size) {
                return Long.compare(a.size, b.size);
            }
            return a.relPath.compareTo(b.relPath);
        });

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.relPath);
        }
    }

    private static void processFile(Path file, Path srcPath, List<FileInfo> results) throws IOException {
        // Читаем байты и декодируем "мягко" — без MalformedInputException.
        // Некорректные последовательности заменяются на U+FFFD.
        byte[] bytes = Files.readAllBytes(file);
        String text = new String(bytes, StandardCharsets.UTF_8);

        // Пропускаем тесты
        if (text.contains("@Test") || text.contains("org.junit.Test")) {
            return;
        }

        String processed = processText(text);
        long size = processed.getBytes(StandardCharsets.UTF_8).length;
        String relPath = srcPath.relativize(file).toString();

        results.add(new FileInfo(size, relPath));
    }

    private static String processText(String text) {
        // Шаг 1+2+4: один проход — удаляем package/import, комментарии и пустые строки.
        String noComments = stripCommentsAndPackageImports(text);

        // Шаг 3: обрезаем символы с кодом < 33 в начале и конце.
        int start = 0;
        int end = noComments.length();
        while (start < end && noComments.charAt(start) < 33) {
            start++;
        }
        while (end > start && noComments.charAt(end - 1) < 33) {
            end--;
        }
        return noComments.substring(start, end);
    }

    /**
     * Один проход по тексту (O(n)):
     *  - удаляет строки package и import целиком;
     *  - удаляет комментарии // ... \n и /* ... *\/ (с учётом строковых литералов);
     *  - удаляет пустые строки из результата.
     */
    private static String stripCommentsAndPackageImports(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);

        int i = 0;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean inString = false;      // внутри "..." или '...'
        char stringQuote = 0;
        boolean escape = false;

        // Для обработки строки: собираем её в буфер, чтобы потом решить,
        // является ли она package/import и не пустая ли она.
        StringBuilder line = new StringBuilder();

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                // ждём конца строки
                if (c == '\n' || c == '\r') {
                    inLineComment = false;
                    // не добавляем перевод строки — комментарий удаляется целиком,
                    // а разделитель строк обработается ниже при flushLine
                    flushLine(line, out);
                    // обработаем \r\n корректно:
                    if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                }
                i++;
                continue;
            }

            if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                    continue;
                }
                // внутри блочного комментария переводы строк сохраняем,
                // чтобы не склеивать соседние строки кода.
                if (c == '\n' || c == '\r') {
                    flushLine(line, out);
                    if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                }
                i++;
                continue;
            }

            if (inString) {
                // внутри строкового литерала
                if (escape) {
                    escape = false;
                    line.append(c);
                } else if (c == '\\') {
                    escape = true;
                    line.append(c);
                } else if (c == stringQuote) {
                    inString = false;
                    line.append(c);
                } else if (c == '\n' || c == '\r') {
                    // незакрытый литерал — считаем, что он закончился (защита от зависания)
                    inString = false;
                    // переводим строку
                    flushLine(line, out);
                    if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                } else {
                    line.append(c);
                }
                i++;
                continue;
            }

            // Обычный режим (вне комментариев и строк)
            if (c == '/' && i + 1 < n) {
                char next = text.charAt(i + 1);
                if (next == '/') {
                    inLineComment = true;
                    i += 2;
                    continue;
                } else if (next == '*') {
                    inBlockComment = true;
                    i += 2;
                    continue;
                }
            }

            if (c == '"' || c == '\'') {
                inString = true;
                stringQuote = c;
                escape = false;
                line.append(c);
                i++;
                continue;
            }

            if (c == '\n' || c == '\r') {
                flushLine(line, out);
                if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') {
                    i++;
                }
                i++;
                continue;
            }

            line.append(c);
            i++;
        }

        // остаток последней строки
        flushLine(line, out);
        return out.toString();
    }

    /**
     * Проверяет накопленную строку: если это package/import — пропускает;
     * если после trim она пустая — пропускает (удаление пустых строк);
     * иначе добавляет строку с '\n'.
     */
    private static void flushLine(StringBuilder line, StringBuilder out) {
        String s = line.toString();
        line.setLength(0);

        String trimmed = s.stripLeading();

        boolean isPackageOrImport =
                trimmed.startsWith("package ") || trimmed.equals("package")
                        || trimmed.startsWith("package;")
                        || trimmed.startsWith("import ") || trimmed.equals("import")
                        || trimmed.startsWith("import;")
                        || trimmed.startsWith("import static ")
                        || trimmed.startsWith("import\t")
                        || trimmed.startsWith("package\t");

        if (isPackageOrImport) {
            return;
        }

        // Удаление пустых строк: строка, состоящая только из пробельных символов,
        // считается пустой.
        if (s.isBlank()) {
            return;
        }

        out.append(s).append('\n');
    }

    private static class FileInfo {
        long size;
        String relPath;

        FileInfo(long size, String relPath) {
            this.size = size;
            this.relPath = relPath;
        }
    }
}
