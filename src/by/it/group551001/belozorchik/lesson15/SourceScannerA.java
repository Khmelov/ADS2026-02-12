package by.it.group551001.belozorchik.lesson15;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;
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

    // для хранения одного результата
    private static class FileResult {
        // после обработки
        int size;
        // путь файла
        String path;

        FileResult(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        // кат срц берем от тек кат проги
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        // превращ в путь
        Path srcPath = Paths.get(src);
        // все подходящие файлы
        List<Path> files = new ArrayList<>();
        // рекурсивно собираем файлы в кат и во всех подкат
        collectJavaFiles(srcPath, files);

        // сюда соберем размеры и пути уже после обработки текста
        List<FileResult> results = new ArrayList<>();

        // обрабатываем каждый найденный файл
        for (Path file : files) {
            String text = readText(file);
            // если файл не получилось прочитать
            if (text == null) {
                continue;
            }
            // файлы с тестами не участвуют
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }
            // удаляем строки пакета и все импорты одним проходом по строкам
            text = removePackageAndImports(text);
            // убираем символы с кодом меньше чем 33 в начале и в конце
            text = trimLessThan33(text);
            int size = text.getBytes(StandardCharsets.UTF_8).length;
            String relativePath = srcPath.relativize(file).toString();
            results.add(new FileResult(size, relativePath));
        }

        // сортируем по размеру а потом по пути
        results.sort(Comparator.comparingInt((FileResult r) -> r.size).thenComparing(r -> r.path));

        // печатаем
        for (FileResult result : results) {
            System.out.println(result.size + " " + result.path);
        }
    }

    // 1 раз обходит каталог и добавляет только файлы java
    private static void collectJavaFiles(Path dir, List<Path> files) {
        // каталога нет
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            // только обычные файлы с нужным расширением и добавляем в список
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .forEach(files::add);
        } catch (IOException e) {
            // при ошибке чтения каталога просто пропускаем этот каталог
        }
    }

    // читает файл как текст
    private static String readText(Path file) {
        try {
            // читаем все байты в массив
            byte[] bytes = Files.readAllBytes(file);
            // декодер для кодировки ютф8
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder();
            // сломанные байты пропускаем
            decoder.onMalformedInput(CodingErrorAction.IGNORE);
            // неподдерживаемые символы тоже
            decoder.onUnmappableCharacter(CodingErrorAction.IGNORE);
            // декодируем байты в обычную строку
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            // если что возвращаем особое пустое значение
            return null;
        }
    }

    // удаляем строки пакета и импортов за один проход
    private static String removePackageAndImports(String text) {
        // сюда - нужные строки
        StringBuilder result = new StringBuilder(text.length());
        // читаем текст построчно
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                // строки пакета и импортов полностью пропускаем
                if (trimmed.startsWith("package ") || trimmed.startsWith("package\t")
                        || trimmed.startsWith("import ") || trimmed.startsWith("import\t")) {
                    continue;
                }
                result.append(line).append('\n');
            }
        } catch (IOException e) {
            // компилятор требует обработку
        }
        // возвращаем собранный текст
        return result.toString();
    }

    // убираем символы с кодом меньше чем 33 с обоих краев текста
    private static String trimLessThan33(String text) {
        // левый
        int start = 0;
        // правый
        int end = text.length();
        // пока слева идут мелкие символы двигаем левый край
        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        // наоборот
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }
        // возвращаем кусок текста между найденными краями
        return text.substring(start, end);
    }
}

