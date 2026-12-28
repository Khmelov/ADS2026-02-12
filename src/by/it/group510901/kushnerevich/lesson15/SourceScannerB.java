package by.it.group510901.kushnerevich.lesson15;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class SourceScannerB {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<FileInfo> results = new ArrayList<>();

        // обходим все папки и подпапки от src
        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)                 // только файлы
                    .filter(p -> p.toString().endsWith(".java")) // только .java
                    .forEach(p -> processFile(p, srcPath, results));
        } catch (IOException e) {
            e.printStackTrace(); // нет папки или нет доступа
        }

        // сортируем: сначала по размеру, при равенстве - по пути
        results.sort(Comparator.comparingLong(FileInfo::getSize)
                .thenComparing(FileInfo::getPath));

        for (FileInfo fi : results) {
            System.out.println(fi.getSize() + " " + fi.getPath());
        }
    }

    // обрабатывает один файл
    private static void processFile(Path file, Path srcPath, List<FileInfo> results) {
        String content;
        try {
            content = readFileIgnoringErrors(file);
        } catch (IOException e) {
            return;
        }

        // тестовые файлы не учитываем
        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        // чистим файл
        String s = removePackageAndImports(content); // package и import
        s = removeComments(s);                       // комментарии
        s = trimControlChars(s);                     // символы < 33 по краям
        s = removeEmptyLines(s);                     // пустые строки

        // размер считаем в байтах уже после очистки
        long size = s.getBytes(StandardCharsets.UTF_8).length;

        // путь делаем относительным от src
        String relPath = srcPath.relativize(file).toString();
        results.add(new FileInfo(size, relPath));
    }

    // читает файл с определением кодировки и заменой битых байтов
    private static String readFileIgnoringErrors(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);

        Charset charset = StandardCharsets.UTF_8;
        int offset = 0;

        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            offset = 3;
        } else if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xFE) {
            charset = StandardCharsets.UTF_16LE;
            offset = 2;
        } else if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFE
                && (bytes[1] & 0xFF) == 0xFF) {
            charset = StandardCharsets.UTF_16BE;
            offset = 2;
        }

        CharsetDecoder decoder = charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);

        return decoder.decode(java.nio.ByteBuffer.wrap(bytes, offset, bytes.length - offset))
                .toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0;
        int len = text.length();

        while (i < len) {
            int lineStart = i;
            int lineEnd = i;
            while (lineEnd < len && text.charAt(lineEnd) != '\n'
                    && text.charAt(lineEnd) != '\r') {
                lineEnd++;
            }
            int afterLine = lineEnd;
            if (afterLine < len) {
                if (text.charAt(afterLine) == '\r') afterLine++;
                if (afterLine < len && text.charAt(afterLine) == '\n') afterLine++;
            }

            String line = text.substring(lineStart, lineEnd);
            String trimmed = line.trim();

            if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                result.append(text, lineStart, afterLine);
            }

            i = afterLine;
        }

        return result.toString();
    }

    // удаляет комментарии
    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);

            // "..." копируем целиком
            if (c == '"') {
                result.append(c);
                i++;
                while (i < len) {
                    char d = text.charAt(i);
                    result.append(d);
                    i++;
                    if (d == '\\' && i < len) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (d == '"') {
                        break;
                    }
                }
            }
            // '...' копируем целиком
            else if (c == '\'') {
                result.append(c);
                i++;
                while (i < len) {
                    char d = text.charAt(i);
                    result.append(d);
                    i++;
                    if (d == '\\' && i < len) {
                        result.append(text.charAt(i));
                        i++;
                    } else if (d == '\'') {
                        break;
                    }
                }
            }
            else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < len && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;
                }
            }
            else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < len
                        && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                    i++;
                }
                if (i + 1 < len) {
                    i += 2;
                } else {
                    i = len;
                }
            }
            else {
                result.append(c);
                i++;
            }
        }

        return result.toString();
    }

    // обрезает символы с кодом < 33
    private static String trimControlChars(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }

    // удаляет пустые строки
    private static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0;
        int len = text.length();

        while (i < len) {
            int lineStart = i;
            int lineEnd = i;
            while (lineEnd < len && text.charAt(lineEnd) != '\n'
                    && text.charAt(lineEnd) != '\r') {
                lineEnd++;
            }
            int afterLine = lineEnd;
            if (afterLine < len) {
                if (text.charAt(afterLine) == '\r') afterLine++;
                if (afterLine < len && text.charAt(afterLine) == '\n') afterLine++;
            }

            // проверка, что строка содержит пустые символы
            boolean isEmpty = true;
            for (int k = lineStart; k < lineEnd; k++) {
                if (text.charAt(k) >= 33) {
                    isEmpty = false;
                    break;
                }
            }

            // если строка не пустая - оставляем её вместе с переводом строки
            if (!isEmpty) {
                result.append(text, lineStart, afterLine);
            }

            i = afterLine;
        }

        int end = result.length();
        while (end > 0 && result.charAt(end - 1) < 33) {
            end--;
        }
        return result.substring(0, end);
    }

    private static class FileInfo {
        private final long size;
        private final String path;

        FileInfo(long size, String path) {
            this.size = size;
            this.path = path;
        }

        long getSize() { return size; }
        String getPath() { return path; }
    }
}