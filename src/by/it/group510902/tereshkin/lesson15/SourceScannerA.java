package by.it.group510902.tereshkin.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class FileInfo {
        long size;
        String path;

        FileInfo(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) throws IOException {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path srcPath = Path.of(src);

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {

            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {

                        try {
                            String text = Files.readString(
                                    path, StandardCharsets.UTF_8
                            );

                            // Пропускаем тестовые файлы
                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Удаляем package и import
                            text = removePackageAndImports(text);

                            // Удаляем крайние символы с кодом < 33
                            text = trimText(text);

                            // Вычисляем размер в байтах
                            long size = text.getBytes(
                                    StandardCharsets.UTF_8
                            ).length;

                            // Относительный путь от src
                            String relativePath = srcPath
                                    .relativize(path)
                                    .toString();

                            results.add(new FileInfo(size, relativePath));

                        } catch (MalformedInputException e) {
                            // Пропускаем файл с некорректной кодировкой
                        } catch (IOException e) {
                            // Пропускаем файл, который не удалось прочитать
                        }
                    });
        }

        // Сортировка по размеру, затем по пути
        results.sort(
                Comparator.comparingLong((FileInfo f) -> f.size)
                        .thenComparing(f -> f.path)
        );

        // Формируем весь вывод заранее
        StringBuilder output = new StringBuilder();

        for (FileInfo file : results) {
            output.append(file.size)
                    .append(" ")
                    .append(file.path)
                    .append('\n');
        }

        // Выводим результат одним вызовом
        System.out.print(output);
    }

    private static String removePackageAndImports(String text) {

        StringBuilder result = new StringBuilder();

        int start = 0;
        int length = text.length();

        while (start < length) {

            int end = text.indexOf('\n', start);

            if (end == -1) {
                end = length;
            }

            int lineEnd = end;

            if (lineEnd > start && text.charAt(lineEnd - 1) == '\r') {
                lineEnd--;
            }

            if (!isPackageOrImport(text, start, lineEnd)) {
                result.append(text, start, end);

                if (end < length) {
                    result.append('\n');
                }
            }

            start = end + 1;
        }

        return result.toString();
    }

    private static boolean isPackageOrImport(
            String text, int start, int end) {

        while (start < end && text.charAt(start) <= 32) {
            start++;
        }

        return startsWithKeyword(text, start, end, "package")
                || startsWithKeyword(text, start, end, "import");
    }

    private static boolean startsWithKeyword(
            String text, int start, int end, String keyword) {

        int keywordEnd = start + keyword.length();

        if (keywordEnd >= end) {
            return false;
        }

        if (!text.regionMatches(start, keyword, 0, keyword.length())) {
            return false;
        }

        return text.charAt(keywordEnd) <= 32;
    }

    private static String trimText(String text) {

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