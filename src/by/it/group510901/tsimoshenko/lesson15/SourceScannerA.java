package by.it.group510901.tsimoshenko.lesson15;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    // Запись о файле: относительный путь и размер обработанного текста
    private static class Item {
        final String path;
        final int size;

        Item(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files;
        try (Stream<Path> stream = Files.walk(root)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<Item> items = new ArrayList<>();
        for (Path file : files) {
            String text = readText(file);

            // Тесты пропускаем
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            text = removePackageAndImports(text);
            text = trimLowChars(text);

            int size = text.getBytes(StandardCharsets.UTF_8).length;
            items.add(new Item(root.relativize(file).toString(), size));
        }

        // Сначала по размеру, при равенстве - по пути
        items.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        for (Item item : items) {
            System.out.println(item.size + " " + item.path);
        }
    }

    // Чтение без MalformedInputException:
    // конструктор String заменяет некорректные байты символом замены, а не бросает исключение
    private static String readText(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    // Один проход по строкам - O(n)
    private static String removePackageAndImports(String text) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String t = line.trim();
                if (t.startsWith("package ") || t.startsWith("import ")) {
                    continue;
                }
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    // Удаление символов с кодом < 33 в начале и в конце
    private static String trimLowChars(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }
        return text.substring(start, end);
    }
}