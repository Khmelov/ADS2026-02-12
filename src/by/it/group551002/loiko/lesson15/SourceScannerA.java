package by.it.group551002.loiko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        try {
            List<Path> javaFiles;
            // Читаем пути, но ИГНОРИРУЕМ папку out и скрытые папки
            try (Stream<Path> walk = Files.walk(Paths.get(src))) {
                javaFiles = walk
                        .filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".java"))
                        .filter(path -> !path.toString().contains(File.separator + "out" + File.separator))
                        .collect(Collectors.toList());
            }

            List<FileData> fileDataList = new ArrayList<>();

            for (Path filePath : javaFiles) {
                try {
                    // Читаем строку. Так быстрее и не виснет на бинарниках.
                    String content = Files.readString(filePath, StandardCharsets.UTF_8);

                    // Пропускаем тесты
                    if (content.contains("@Test") || content.contains("org.junit.Test"))
                        continue;

                    String processed = processContent(content);
                    int size = processed.getBytes(StandardCharsets.UTF_8).length;

                    String relativePath = Paths.get(src).relativize(filePath).toString();

                    fileDataList.add(new FileData(size, relativePath));

                } catch (Exception e) {
                    // Пропускаем файлы, которые не читаются
                    continue;
                }
            }

            // Сортировка: по размеру, затем по пути
            Collections.sort(fileDataList, (a, b) -> {
                if (a.size != b.size)
                    return Integer.compare(a.size, b.size);
                return a.path.compareTo(b.path);
            });

            for (FileData fd : fileDataList)
                System.out.println(fd.size + " " + fd.path);

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }

    private static String processContent(String content) {
        StringBuilder result = new StringBuilder();
        String[] lines = content.split("\n", -1);

        for (String line : lines) {
            String trimmed = line.trim();
            // Удаляем package и import
            if (trimmed.startsWith("package ") || trimmed.startsWith("import "))
                continue;
            result.append(line).append("\n");
        }

        String processed = result.toString();

        // Обрезаем невидимые символы (пробелы, табы) в начале и в конце
        int start = 0;
        while (start < processed.length() && processed.charAt(start) < 33)
            start++;

        int end = processed.length() - 1;
        while (end >= start && processed.charAt(end) < 33)
            end--;

        if (start <= end)
            return processed.substring(start, end + 1);
        else
            return "";
    }

    private static class FileData {
        int size;
        String path;

        FileData(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }
}