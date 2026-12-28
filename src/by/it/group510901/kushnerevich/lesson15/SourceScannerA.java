package by.it.group510901.kushnerevich.lesson15;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class SourceScannerA {

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        // для размера и пути
        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)                 // только файлы, не папки
                    .filter(p -> p.toString().endsWith(".java")) // только .java
                    .forEach(p -> processFile(p, srcPath, results)); // обрабатываем каждый
        } catch (IOException e) {
            e.printStackTrace();
        }

        // сортируем: по размеру, по пути
        results.sort(Comparator.comparingLong(FileInfo::getSize)
                .thenComparing(FileInfo::getPath));

        for (FileInfo fi : results) {
            System.out.println(fi.getSize() + " " + fi.getPath());
        }
    }

    private static void processFile(Path file, Path srcPath, List<FileInfo> results) {
        String content;
        try {
            content = readFileIgnoringErrors(file);
        } catch (IOException e) {
            return;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String processed = removePackageAndImports(content);
        processed = trimControlChars(processed);

        // размер считаем в байтах после очистки
        long size = processed.getBytes(StandardCharsets.UTF_8).length;
        String relPath = srcPath.relativize(file).toString();

        results.add(new FileInfo(size, relPath));
    }

    private static String readFileIgnoringErrors(Path file) throws IOException {
        java.nio.charset.CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(java.nio.charset.CodingErrorAction.REPLACE)
                .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPLACE);

        try (Reader reader = new InputStreamReader(Files.newInputStream(file), decoder)) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[8192]; // читаем кусками
            int n;
            while ((n = reader.read(buf)) != -1) {
                sb.append(buf, 0, n);
            }
            return sb.toString();
        }
    }

    // удаляем строку package и все строки import за один проход по тексту
    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0;
        int len = text.length();

        while (i < len) {
            // ищем границы текущей строки
            int lineStart = i;
            int lineEnd = i;
            while (lineEnd < len && text.charAt(lineEnd) != '\n' && text.charAt(lineEnd) != '\r') {
                lineEnd++;
            }

            // позиция сразу после перевода строки (учитываем \r\n, \n и \r)
            int afterLine = lineEnd;
            if (afterLine < len) {
                if (text.charAt(afterLine) == '\r') afterLine++;
                if (afterLine < len && text.charAt(afterLine) == '\n') afterLine++;
            }

            // смотрим, что за строка
            String line = text.substring(lineStart, lineEnd);
            String trimmed = line.trim();
            boolean isPackage = trimmed.startsWith("package ");
            boolean isImport = trimmed.startsWith("import ");

            // оставляем строку как есть
            if (!isPackage && !isImport) {
                result.append(text, lineStart, afterLine);
            }

            i = afterLine;
        }

        return result.toString();
    }

    // обрезает символы с кодом < 33 в начале и в конце
    private static String trimControlChars(String text) {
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