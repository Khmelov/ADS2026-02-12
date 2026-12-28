package by.it.group510901.pshanichny.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class FileEntry {
        final int size;
        final String relativePath;

        FileEntry(int size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Path.of(src);

        if (!Files.exists(srcPath)) {
            return;
        }

        List<FileEntry> results = new ArrayList<>();

        // Рекурсивно обходим src и все его подкаталоги (только чтение)
        try (Stream<Path> walk = Files.walk(srcPath)) {
            List<Path> javaFiles = walk
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList();

            for (Path file : javaFiles) {
                String content = readFileIgnoringMalformed(file);

                // Пропускаем тестовые файлы ДО удаления импортов (иначе потеряем org.junit.Test)
                if (content.contains("@Test") || content.contains("org.junit.Test")) {
                    continue;
                }

                String processed = processText(content);
                int byteSize = processed.getBytes(StandardCharsets.UTF_8).length;
                String relativePath = srcPath.relativize(file).toString();

                results.add(new FileEntry(byteSize, relativePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Сортируем по размеру (по возрастанию), при равенстве — лексикографически по пути
        results.sort(Comparator.comparingInt((FileEntry f) -> f.size)
                .thenComparing(f -> f.relativePath));

        StringBuilder out = new StringBuilder();
        for (FileEntry entry : results) {
            out.append(entry.size).append(' ').append(entry.relativePath).append('\n');
        }
        System.out.print(out);
    }

    // Читает файл в UTF-8, игнорируя некорректные последовательности байтов (без MalformedInputException)
    private static String readFileIgnoringMalformed(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    // Удаление package/import и обрезка символов с кодом < 33 за O(n)
    private static String processText(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        while (i < len) {
            int lineStart = i;
            while (i < len && text.charAt(i) != '\n') {
                i++;
            }
            if (i < len && text.charAt(i) == '\n') {
                i++;
            }
            int lineEnd = i;

            // Пропускаем пробелы и табуляции в начале строки
            int pos = lineStart;
            while (pos < lineEnd && (text.charAt(pos) == ' ' || text.charAt(pos) == '\t')) {
                pos++;
            }

            if (!startsWithKeyword(text, pos, lineEnd, "package")
                    && !startsWithKeyword(text, pos, lineEnd, "import")) {
                sb.append(text, lineStart, lineEnd);
            }
        }

        // Удаляем символы с кодом < 33 в начале и конце текста двумя указателями
        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }

        return sb.substring(start, end);
    }

    // Проверяет, начинается ли строка с ключевого слова, за которым идёт пробельный символ
    private static boolean startsWithKeyword(String text, int offset, int limit, String keyword) {
        int kwLen = keyword.length();
        if (offset + kwLen > limit) {
            return false;
        }
        if (!text.regionMatches(offset, keyword, 0, kwLen)) {
            return false;
        }
        if (offset + kwLen == limit) {
            return true;
        }
        char next = text.charAt(offset + kwLen);
        return next == ' ' || next == '\t' || next == '\r' || next == '\n';
    }
}