package by.it.group510902.karcheuski.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SourceScannerA {

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src).toAbsolutePath().normalize();

        List<FileInfo> results = new ArrayList<>();

        Files.walkFileTree(srcPath, new SimpleFileVisitor<Path>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                if (file.toString().endsWith(".java")) {
                    try {
                        // Быстрое чтение байтов
                        byte[] bytes = Files.readAllBytes(file);
                        String text = new String(bytes, StandardCharsets.UTF_8);

                        // Проверка на тесты (быстро)
                        if (text.contains("@Test") || text.contains("org.junit.Test")) {
                            return FileVisitResult.CONTINUE;
                        }

                        // Обработка
                        String processed = processText(text);

                        // Считаем размер в байтах
                        long size = processed.getBytes(StandardCharsets.UTF_8).length;
                        String relPath = srcPath.relativize(file).toString();

                        results.add(new FileInfo(size, relPath));
                    } catch (IOException e) {
                        // Игнорируем ошибки чтения
                    }
                }
                return FileVisitResult.CONTINUE;
            }
        });

        // Сортировка: по размеру, затем лексикографически
        results.sort(Comparator.comparingLong((FileInfo f) -> f.size)
                .thenComparing(f -> f.relPath));

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.relPath);
        }
    }

    private static String processText(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        // 1. Удаление package и import за один проход O(n)
        while (i < len) {
            int lineStart = i;
            while (i < len && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                i++;
            }
            int lineEnd = i;

            // Используем быструю проверку без substring и регулярок
            boolean isPackageOrImport = false;
            int p = lineStart;
            while (p < lineEnd && text.charAt(p) <= 32) p++; // пропуск пробелов
            if (p + 7 <= lineEnd && text.startsWith("package", p)) isPackageOrImport = true;
            else if (p + 6 <= lineEnd && text.startsWith("import", p)) isPackageOrImport = true;

            if (!isPackageOrImport) {
                sb.append(text, lineStart, lineEnd);
                if (i < len) {
                    sb.append('\n'); // нормализуем переводы строк
                    if (text.charAt(i) == '\r' && i + 1 < len && text.charAt(i + 1) == '\n') {
                        i++;
                    }
                }
            }

            if (i < len) i++; // пропускаем \n или \r
        }

        // 2. Удаление символов с кодом <33 в начале и конце
        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) start++;
        while (end > start && sb.charAt(end - 1) < 33) end--;

        return sb.substring(start, end);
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
