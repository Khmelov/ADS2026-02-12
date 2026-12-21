package by.it.group510901.sinyak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    // Класс для хранения размера текста в байтах и относительного пути к файлу
    private static class FileData {
        final int size;
        final String path;

        FileData(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        // Получаем путь к корневому каталогу src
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

        // Параллельно читаем и обрабатываем файлы для максимальной производительности
        List<FileData> resultList = javaFiles.parallelStream().map(p -> {
            try {
                String content = Files.readString(p);

                // Исключаем тестовые файлы
                if (content.contains("@Test") || content.contains("org.junit.Test")) {
                    return null;
                }

                // Удаляем package, import и крайние символы < 33
                String processed = process(content);
                int size = processed.getBytes(StandardCharsets.UTF_8).length;
                String relativePath = root.relativize(p).toString();

                return new FileData(size, relativePath);
            } catch (MalformedInputException e) {
                // Игнорируем ошибки MalformedInputException
                return null;
            } catch (IOException e) {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toList());

        // Сортируем: сначала по размеру (по возрастанию), при равенстве - лексикографически по пути
        resultList.sort((a, b) -> {
            int cmp = Integer.compare(a.size, b.size);
            if (cmp != 0) {
                return cmp;
            }
            return a.path.compareTo(b.path);
        });

        // Буферизуем весь вывод в один StringBuilder для мгновенного вывода в System.out
        StringBuilder output = new StringBuilder(resultList.size() * 64);
        for (FileData fileData : resultList) {
            output.append(fileData.size).append(' ').append(fileData.path).append('\n');
        }
        System.out.print(output);
    }

    /**
     * Обработка текста за O(n):
     * 1. Удаление строки package и всех импортов.
     * 2. Удаление символов с кодом < 33 в начале и в конце текста.
     */
    private static String process(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        String[] lines = text.split("\r?\n");

        //очистка от пробелов и др в каждой строке и удаление строки с package
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append('\n');
        }

        // Удаление символов с кодом < 33 в начале текста
        int start = 0;
        while (start < sb.length() && sb.charAt(start) < 33) {
            start++;
        }

        // Удаление символов с кодом < 33 в конце текста
        int end = sb.length();
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }
}
