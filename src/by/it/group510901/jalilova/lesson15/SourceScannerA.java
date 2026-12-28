package by.it.group510901.jalilova.lesson15;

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

    private static class FileInfo {
        final int size;
        final String relativePath;

        FileInfo(int size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        String content = readIgnoringMalformed(p);
                        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                            return;
                        }

                        String processed = processText(content);
                        int byteSize = processed.getBytes(StandardCharsets.UTF_8).length;
                        String relPath = root.relativize(p).toString();

                        results.add(new FileInfo(byteSize, relPath));
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        results.sort(Comparator
                .comparingInt((FileInfo f) -> f.size)
                .thenComparing(f -> f.relativePath)); //Сначала по размеру, потом лексиграфически

        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.relativePath);
        }
    }

    // Чтение файла с игнорированием MalformedInputException
    private static String readIgnoringMalformed(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    // Удаление package, import за O(n) и обрезка символов < 33 по краям
    private static String processText(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);

        int i = 0;
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            } else {
                lineEnd++; // включаем символ '\n' в текущую строку
            }

            // Пропускаем пробельные символы в начале строки для проверки ключевых слов
            int j = i;
            while (j < lineEnd && text.charAt(j) <= ' ') {
                j++;
            }

            boolean isPackage = text.startsWith("package", j)
                    && (j + 7 == lineEnd || text.charAt(j + 7) <= ' ');
            boolean isImport = text.startsWith("import", j)
                    && (j + 6 == lineEnd || text.charAt(j + 6) <= ' ');

            if (!isPackage && !isImport) {
                sb.append(text, i, lineEnd);
            }

            i = lineEnd;
        }

        // Удаление символов с кодом < 33 в начале и конце текста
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
}
