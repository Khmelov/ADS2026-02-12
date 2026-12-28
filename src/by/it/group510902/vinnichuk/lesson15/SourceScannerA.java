package by.it.group510902.vinnichuk.lesson15;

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

//обходим все файлы внутри src и собираем java-файлы
//чистим от package, import, крайние пробелы и замиряем вес в байтах
//выводим от самого легкого к тяжелому
public class SourceScannerA {

    //класс для совмещения размера и пути
    private static class FileData {
        final long size;
        final String relativePath;

        FileData(long size, String relativePath) {
            this.size = size;
            this.relativePath = relativePath;
        }
    }

    public static void main(String[] args) {
        //доступ к файлам
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src); //превращаем в объект path

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        //список для готовых объектов
        List<FileData> results = new ArrayList<>();

        //создаем поток, чтобы прочитать все файлы
        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> processFile(path, srcPath, results));
        } catch (IOException e) {
            System.err.println("Ошибка обхода каталога: " + e.getMessage());
        }

        //сортируем results, по размеру и если надо по алфавиту
        results.sort(Comparator.comparingLong((FileData f) -> f.size)
                .thenComparing(f -> f.relativePath));

        //печать отсортированного списка
        for (FileData data : results) {
            System.out.println(data.size + " " + data.relativePath);
        }
    }

    //метод обработки конкретного файла
    private static void processFile(Path file, Path root, List<FileData> results) {
        String content = readFileIgnoringErrors(file);
        if (content == null) {
            return;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String withoutHeaders = removePackageAndImports(content);
        String trimmed = trimControlChars(withoutHeaders);

        //переводим в массив байтов
        long byteSize = trimmed.getBytes(StandardCharsets.UTF_8).length;
        //вычисление пути
        String relativePath = root.relativize(file).toString();

        //готовая пара в общий список
        results.add(new FileData(byteSize, relativePath));
    }

    private static String readFileIgnoringErrors(Path path) {
        try {
            //считываем файл как массив сырых байтов
            byte[] bytes = Files.readAllBytes(path);
            //объект декодера
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    //битую последовательность просто выкидываем
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            //не переводится в символ Юникод-игнорируем
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String removePackageAndImports(String text) {
        //StringBuilder по длине текста
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0; //начало строки

        while (i < n) {
            //захватываем \n если есть - в переменную lineEnd
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            } else {
                lineEnd++;
            }

            int j = i;
            while (j < lineEnd && text.charAt(j) <= ' ' && text.charAt(j) != '\n' && text.charAt(j) != '\r') {
                j++;
            }

            boolean isPackage = text.startsWith("package ", j) || text.startsWith("package\t", j);
            boolean isImport = text.startsWith("import ", j) || text.startsWith("import\t", j);

            //если их нет, то полностью копируем и идем дальше
            if (!isPackage && !isImport) {
                sb.append(text, i, lineEnd);
            }

            i = lineEnd;
        }

        return sb.toString();
    }

    private static String trimControlChars(String text) {
        int start = 0; //с начала
        int end = text.length(); //с конца

        //левая граница вправо
        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        //правая граница влево
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }

        //возращаем вырезанную подстроку
        return text.substring(start, end);
    }
}

