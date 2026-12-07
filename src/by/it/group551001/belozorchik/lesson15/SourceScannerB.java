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

public class SourceScannerB {

    // для хранения одного результата
    private static class FileResult {
        // размер текста после обработки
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
        // превращаем строку кат в путь
        Path srcPath = Paths.get(src);
        // сюда все подходящие файлы
        List<Path> files = new ArrayList<>();
        // рекурсивно собираем файлы в кат и во всех подкат
        collectJavaFiles(srcPath, files);

        // сюда размеры и пути уже ПОСЛЕ обработки текста
        List<FileResult> results = new ArrayList<>();

        // обрабатываем каждый найденный файл
        for (Path file : files) {
            String text = readText(file);
            // файл не получилось прочитать
            if (text == null) {
                continue;
            }
            // файлы с тестами не участвуют в обработке
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }
            // удаляем строки пакета и все импорты одним проходом по строкам
            text = removePackageAndImports(text);
            // удаляем все комы одним проходом по символам
            text = removeComments(text);
            // убираем символы с кодом меньше чем 33 в начале и в конце
            text = trimLessThan33(text);
            // удаляем пустые строки и строки только из пробелов
            text = removeEmptyLines(text);
            // размер полученного текста в байтах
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

    // 1 обход кат и добавляет только файлы java
    private static void collectJavaFiles(Path dir, List<Path> files) {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            // файлы с нужным расширением и добавляем в список
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .forEach(files::add);
        } catch (IOException e) {
            // при ошибке чтения каталога просто пропускаем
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

    // удаляет все комы за один проход по символам текста
    private static String removeComments(String text) {
        // сюда текст уже без комментариев
        StringBuilder result = new StringBuilder(text.length());
        // строка в кавычках
        boolean inString = false;
        // символьный литерал в одинарных кавычках
        boolean inChar = false;
        // строчный ком до конца строки
        boolean inLineComment = false;
        // блочный ком до закрывающих символов
        boolean inBlockComment = false;
        // текстовый блок в тройных кавычках
        boolean inTextBlock = false;

        // идем по всем символам текста один раз
        for (int i = 0; i < text.length(); i++) {
            // текущий символ
            char c = text.charAt(i);
            // следующий символ или ноль если символа уже нет
            char next = i + 1 < text.length() ? text.charAt(i + 1) : '\0';

            // для строчного кома
            if (inLineComment) {
                // перевод строки уже не ком поэтому сохраняем его и выходим
                if (c == '\n') {
                    inLineComment = false;
                    result.append(c);
                }
                // все остальные символы пропускаем
                continue;
            }

            // для блочного кома
            if (inBlockComment) {
                // переводы строк внутри сохраняем
                if (c == '\n') {
                    result.append(c);
                    continue;
                }
                // если увидели закрытие кома то заканчиваем его и пропускаем оба символа
                if (c == '*' && next == '/') {
                    i++;
                    inBlockComment = false;
                }
                // символы внутри не добавляем в результат
                continue;
            }

            // для текстового блока где комы не работают
            if (inTextBlock) {
                // символы копируем в результат
                result.append(c);
                // если встретились три кавычки подряд то текстовый блок закончился
                if (c == '"' && i + 2 < text.length() && text.charAt(i + 1) == '"' && text.charAt(i + 2) == '"') {
                    result.append("\"\"");
                    i += 2;
                    inTextBlock = false;
                }
                continue;
            }

            // для обычной строки в кавычках
            if (inString) {
                // символ строки копируем в результат
                result.append(c);
                // экранированный символ копируем сразу вместе с обратным слэшем
                if (c == '\\' && i + 1 < text.length()) {
                    result.append(next);
                    i++;
                    continue;
                }
                // закрывающая кавычка или перевод строки заканчивают строку
                if (c == '"' || c == '\n') {
                    inString = false;
                }
                continue;
            }

            // для символьного литерала
            if (inChar) {
                // символ литерала копируем в результат
                result.append(c);
                // экранированный символ копируем сразу вместе с обратным слэшем
                if (c == '\\' && i + 1 < text.length()) {
                    result.append(next);
                    i++;
                    continue;
                }
                // закрывающая кавычка или перевод строки заканчивают литерал
                if (c == '\'' || c == '\n') {
                    inChar = false;
                }
                continue;
            }

            // обычная часть кода вне строк и комментариев
            // начало строчного кома переключает режим и сами символы пропускаем
            if (c == '/' && next == '/') {
                inLineComment = true;
                i++;
                continue;
            }
            // начало блочного кома переключает режим и сами символы пропускаем
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }
            // три кавычки подряд начинают текстовый блок
            if (c == '"' && i + 2 < text.length() && text.charAt(i + 1) == '"' && text.charAt(i + 2) == '"') {
                inTextBlock = true;
                result.append("\"\"\"");
                i += 2;
                continue;
            }
            // одна кавычка начинает обычную строку
            if (c == '"') {
                inString = true;
                result.append(c);
                continue;
            }
            // одинарная кавычка начинает символьный литерал
            if (c == '\'') {
                inChar = true;
                result.append(c);
                continue;
            }
            // любой другой символ обычного кода просто копируем
            result.append(c);
        }
        // возвращаем текст уже без комов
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

    // удаляет пустые строки и строки только из пробелов
    private static String removeEmptyLines(String text) {
        // сюда непустые строки
        StringBuilder result = new StringBuilder(text.length());
        // читаем текст построчно
        try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // пустые строки полностью пропускаем
                if (line.trim().isEmpty()) {
                    continue;
                }
                // перед очередной строкой добавляем перевод строки если результат уже не пустой
                if (result.length() > 0) {
                    result.append('\n');
                }
                // добавляем саму строку как есть
                result.append(line);
            }
        } catch (IOException e) {
            // компилятор требует обработку
        }
        // возвращаем собранный текст
        return result.toString();
    }
}

