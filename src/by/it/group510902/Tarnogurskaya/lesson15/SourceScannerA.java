package by.it.group510902.Tarnogurskaya.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    public static void main(String[] args) throws IOException {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<FileInfo> results = new ArrayList<>();
        List<Path> javaFiles;

        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    // Оставляем только обычные файлы
                    .filter(Files::isRegularFile)
                    // Оставляем только файлы Java
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        for (Path file : javaFiles) {
            String content;
            try {
                byte[] bytes = Files.readAllBytes(file);
                content = new String(bytes, StandardCharsets.UTF_8);
            } catch (IOException e) {
                // Пропускаем файл при ошибке чтения
                continue;
            }
            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                continue;
            }
            // Удаляем строки package и import
            String processed = removePackageAndImports(content);
            // Удаляем символы с кодом меньше 33 по краям текста
            processed = stripLowChars(processed);

            int sizeInBytes = processed.getBytes(StandardCharsets.UTF_8).length;
            // Получаем относительный путь файла от папки src
            String relPath = srcPath.relativize(file).toString();
            // Сохраняем путь и размер файла
            results.add(new FileInfo(relPath, sizeInBytes));
        }

        // Сортируем по размеру, при равенстве — по пути
        results.sort(Comparator
                .comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.path));
        // Выводим размер и путь каждого файла
        for (FileInfo fi : results) {
            System.out.println(fi.size + " " + fi.path);
        }
    }

    private static String removePackageAndImports(String text) {
        // Объект для формирования обработанного текста
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0;
        int n = text.length();
        // Последовательно обрабатываем каждую строку
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;

            String line = text.substring(i, lineEnd);
            // Убираем пробелы по краям для проверки
            String trimmed = line.trim();
            // Проверяем, нужно ли пропустить строку
            boolean skip = trimmed.startsWith("package")
                    || trimmed.startsWith("import");
            if (!skip) {
                sb.append(line);
                // Сохраняем перенос строки
                if (lineEnd < n) sb.append('\n');
            }
            i = lineEnd + 1;
        }

        return sb.toString();
    }

    // Метод удаления символов с кодом меньше 33
    private static String stripLowChars(String text) {
        int start = 0;
        int end = text.length();
        // Сдвигаем начало до первого значимого символа
        while (start < end && text.charAt(start) < 33) start++;
        // Сдвигаем конец до последнего значимого символа
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }

    private static class FileInfo {
        final String path; // Относительный путь
        final int size;    // Размер в байтах

        // Конструктор класса
        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }
}