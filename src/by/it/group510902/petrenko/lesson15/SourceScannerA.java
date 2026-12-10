package by.it.group510902.petrenko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("NewClassNamingConvention")
public class SourceScannerA {
    public static void main(String[] args) {
        // Корневая папка src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Result> results = new ArrayList<>();

        // Обход всех .java файлов
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            // Чтение файла с игнорированием ошибок кодировки
                            String text = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                            // Пропуск тестовых файлов
                            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                return;
                            }
                            // Очистка текста и подсчёт размера
                            String cleaned = process(text);
                            byte[] bytes = cleaned.getBytes(StandardCharsets.UTF_8);
                            // Сохранение результата
                            String relPath = root.relativize(p).toString();
                            results.add(new Result(relPath, bytes.length));
                        } catch (IOException e) {
                            // Файл не читается — пропускаем
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        // Сортировка: по размеру, затем лексикографически по пути
        results.sort(Comparator.comparingInt((Result r) -> r.size)
                .thenComparing(r -> r.path));
        // Вывод результатов
        for (Result r : results) {
            System.out.println(r.size + " " + r.path);
        }
    }
    private static String process(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();
        // Построчная обработка: удаление package и import
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            String line = text.substring(i, lineEnd);
            String trimmed = line.stripLeading();

            // Пропускаем строки package и import
            if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                sb.append(line).append('\n');
            }
            i = lineEnd + 1;
        }
        String result = sb.toString();

        // Обрезка символов с кодом < 33 в начале и конце
        int start = 0;
        int end = result.length();
        while (start < end && result.charAt(start) < 33) start++;
        while (end > start && result.charAt(end - 1) < 33) end--;

        return result.substring(start, end);
    }

    private static class Result {
        final String path;
        final int size;
        Result(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}