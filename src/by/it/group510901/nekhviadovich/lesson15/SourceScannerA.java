package by.it.group510901.nekhviadovich.lesson15;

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

    // вспомогательный класс для хранения размера файла и его пути
    private static class FileInfo {
        final long size;
        final String relativePath;

        FileInfo(long size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        // формируем путь к папке src в текущей директории проекта
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        // если папки src нет или это не директория выходим
        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<FileInfo> results = new ArrayList<>();

        // рекурсивно обходим все файлы внутри src
        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> {
                        // читаем содержимое файла с защитой от битой кодировки
                        String content = readFileIgnoringErrors(path);
                        // пропускаем файл если он не прочитался или это юнит тест
                        if (content == null || content.contains("@Test") || content.contains("org.junit.Test")) {
                            return;
                        }

                        // удаляем package import и пробелы по краям
                        String cleaned = processContent(content);
                        // считаем размер очищенного текста в байтах в кодировке utf 8
                        long byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;
                        // получаем путь файла относительно папки src
                        String relPath = srcPath.relativize(path).toString();

                        results.add(new FileInfo(byteSize, relPath));
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // сортируем сначала по размеру потом по пути в алфавитном порядке
        results.sort(Comparator.comparingLong((FileInfo f) -> f.size)
                .thenComparing(f -> f.relativePath));

        // выводим результат в консоль
        for (FileInfo info : results) {
            System.out.println(info.size + " " + info.relativePath);
        }
    }

    private static String readFileIgnoringErrors(Path path) {
        try {
            // читаем файл как массив сырых байтов чтобы не упасть на кривых символах
            byte[] bytes = Files.readAllBytes(path);
            // настраиваем декодер так чтобы он просто игнорировал битые байты вместо исключения
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String processContent(String content) {
        int len = content.length();
        StringBuilder sb = new StringBuilder(len);
        int i = 0;

        // проходим по тексту за один проход по индексам начала и конца каждой строки
        while (i < len) {
            int lineEnd = content.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = len;
            } else {
                lineEnd++;
            }

            // пропускаем пробелы и табы в начале строки чтобы дойти до первого слова
            int trimmedStart = i;
            while (trimmedStart < lineEnd && content.charAt(trimmedStart) <= ' ' && content.charAt(trimmedStart) != '\n') {
                trimmedStart++;
            }

            // проверяем начинается ли строка со слова package или import с пробелом после него
            boolean isPackage = content.startsWith("package", trimmedStart)
                    && (trimmedStart + 7 < lineEnd && Character.isWhitespace(content.charAt(trimmedStart + 7)));
            boolean isImport = content.startsWith("import", trimmedStart)
                    && (trimmedStart + 6 < lineEnd && Character.isWhitespace(content.charAt(trimmedStart + 6)));

            // копируем строку в результат только если это не package и не import
            if (!isPackage && !isImport) {
                sb.append(content, i, lineEnd);
            }

            i = lineEnd;
        }

        // двумя указателями отрезаем все символы с кодом меньше 33 в начале и конце текста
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
