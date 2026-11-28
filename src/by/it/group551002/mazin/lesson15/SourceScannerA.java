package lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    // Вспомогательный класс для хранения результата по каждому файлу
    private static class FileData {
        final int size;
        final String relativePath;

        FileData(int size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            System.err.println("Каталог src не найден: " + src);
            return;
        }

        List<FileData> results = new ArrayList<>();

        // Настраиваем декодер для игнорирования MalformedInputException
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            // Читаем байты и декодируем с игнорированием битых символов
                            byte[] rawBytes = Files.readAllBytes(path);
                            String content = decoder.decode(ByteBuffer.wrap(rawBytes)).toString();

                            // Исключаем файлы с тестами
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            // Обработка текста за O(n)
                            String processedText = processContent(content);

                            // Вычисляем размер в байтах (в UTF-8) и относительный путь
                            int byteSize = processedText.getBytes(StandardCharsets.UTF_8).length;
                            String relPath = srcPath.relativize(path).toString();

                            results.add(new FileData(byteSize, relPath));
                        } catch (IOException e) {
                            // Игнорируем ошибки чтения отдельных файлов
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Сортировка: сначала по размеру, затем лексикографически по пути
        results.sort(Comparator.comparingInt((FileData f) -> f.size)
                .thenComparing(f -> f.relativePath));

        // Вывод в консоль
        for (FileData data : results) {
            System.out.println(data.size + " " + data.relativePath);
        }
    }

    /**
     * Удаляет строки package и import за O(n), а также символы с кодом < 33 по краям.
     */
    private static String processContent(String text) {
        int len = text.length();
        StringBuilder sb = new StringBuilder(len);

        int lineStart = 0;
        for (int i = 0; i <= len; i++) {
            if (i == len || text.charAt(i) == '\n') {
                // Находим первый непробельный символ в текущей строке
                int firstNonSpace = lineStart;
                while (firstNonSpace < i && text.charAt(firstNonSpace) <= ' ') {
                    firstNonSpace++;
                }

                // Проверяем, начинается ли строка с "package " или "import "
                boolean isPackage = text.startsWith("package ", firstNonSpace) || text.startsWith("package\t", firstNonSpace);
                boolean isImport = text.startsWith("import ", firstNonSpace) || text.startsWith("import\t", firstNonSpace);

                // Если это не package и не import, сохраняем строку (вместе с символом переноса)
                if (!isPackage && !isImport) {
                    int lineEnd = (i < len) ? i + 1 : i;
                    sb.append(text, lineStart, lineEnd);
                }

                lineStart = i + 1;
            }
        }

        // Удаляем все символы с кодом < 33 в начале и конце итогового текста за O(n)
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

