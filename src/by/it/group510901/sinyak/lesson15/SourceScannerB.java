package by.it.group510901.sinyak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerB {

    // Класс для хранения размера текста в байтах и относительного пути
    private static class FileData {
        final int size;
        final String path;

        FileData(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        // Корневой каталог src проекта
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        // Находим все .java файлы
        List<Path> javaFiles;
        try (Stream<Path> paths = Files.walk(root)) {
            javaFiles = paths.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        } catch (IOException e) {
            javaFiles = new ArrayList<>();
        }

        // Параллельно читаем и обрабатываем файлы
        List<FileData> resultList = javaFiles.parallelStream().map(p -> {
            String content = readFileSafely(p);
            if (content == null) {
                return null;
            }

            // Игнорируем файлы тестов
            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                return null;
            }

            // Выполняем требования задания B:
            // 1. Удаляем комментарии за O(n)
            // 2. Удаляем package, import и пустые строки
            // 3. Обрезаем крайние символы с кодом < 33
            String processed = process(content);

            int size = processed.getBytes(StandardCharsets.UTF_8).length;
            String relativePath = root.relativize(p).toString();

            return new FileData(size, relativePath);
        }).filter(Objects::nonNull).collect(Collectors.toList());

        // Сортировка: сначала по возрастанию размера, затем лексикографически по пути
        resultList.sort((a, b) -> {
            int cmp = Integer.compare(a.size, b.size);
            if (cmp != 0) {
                return cmp;
            }
            return a.path.compareTo(b.path);
        });

        // Буферизуем весь вывод для мгновенного вывода
        StringBuilder output = new StringBuilder(resultList.size() * 64);
        for (FileData fileData : resultList) {
            output.append(fileData.size).append(' ').append(fileData.path).append('\n');
        }
        System.out.print(output);
    }

    /**
     * Корректное чтение файла с обработкой MalformedInputException.
     * При невалидных байтах UTF-8 используем декодер с игнорированием дефектных символов.
     */
    private static String readFileSafely(Path path) {
        try {
            return Files.readString(path);
        } catch (MalformedInputException e) { //если в файле есть символы не в коръдировке UTF-8 а например в Windows 1251
            try {
                byte[] bytes = Files.readAllBytes(path);
                CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.IGNORE) // игнорирование неправильной последователььности байтов
                        .onUnmappableCharacter(CodingErrorAction.IGNORE); // если байт нельзя сопоставить ни с одним символом UTF-8
                return decoder.decode(ByteBuffer.wrap(bytes)).toString();
            } catch (IOException ex) {
                return null;
            }
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Комплексная обработка текста:
     * - Удаление всех комментариев (однострочных и многострочных) за O(n);
     * - Удаление объявления package и импортов;
     * - Удаление пустых строк;
     * - Удаление символов < 33 в начале и конце.
     */
    private static String process(String text) {
        // Шаг 1: Удаляем комментарии конечным автоматом
        String noComments = removeComments(text);

        // Шаг 2: Удаляем package, import и пустые строки
        StringBuilder sb = new StringBuilder(noComments.length());
        String[] lines = noComments.split("\r?\n");

        for (String line : lines) {
            String trimmed = line.trim();
            // Пропускаем пустые строки
            if (trimmed.isEmpty()) {
                continue;
            }
            // Пропускаем строки package и import
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append('\n');
        }

        // Шаг 3: Удаляем символы < 33 в начале и конце полученного текста
        int start = 0;
        while (start < sb.length() && sb.charAt(start) < 33) {
            start++;
        }

        int end = sb.length();
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }

    /**
     * Удаление комментариев за O(n) от длины текста.
     * Учитывает строковые ("...") и символьные ('...') литералы,
     * а также экранированные символы в них.
     */
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        boolean inBlockComment = false;
        boolean inLineComment = false;
        boolean inString = false;
        boolean inChar = false;

        while (i < n) {
            char c = text.charAt(i);

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    sb.append('\n');
                }
                i++;
            } else if (inBlockComment) {
                if (c == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    if (c == '\n') {
                        sb.append('\n');
                    }
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = false;
                    }
                    i++;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(text.charAt(i + 1));
                    i += 2;
                } else {
                    if (c == '\'') {
                        inChar = false;
                    }
                    i++;
                }
            } else {
                if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                    inLineComment = true;
                    i += 2;
                } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                    inBlockComment = true;
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                    sb.append(c);
                    i++;
                }
            }
        }

        return sb.toString();
    }
}
