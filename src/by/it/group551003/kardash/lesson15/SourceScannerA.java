package by.it.group551003.kardash.lesson15;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    // Класс для хранения данных о файле (путь и размер)
    private static class FileInfo {
        String relativePath;
        int sizeInBytes;

        FileInfo(String relativePath, int sizeInBytes) {
            this.relativePath = relativePath;
            this.sizeInBytes = sizeInBytes;
        }
    }

    public static void main(String[] args) {
        // Получаем абсолютный путь к корневой папке src
        String absoluteSrcDir = System.getProperty("user.dir")
                + java.io.File.separator + "src" + java.io.File.separator;
        Path srcRoot = Paths.get(absoluteSrcDir);

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcRoot)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {
                        try {
                            // Читаем файл как байты и декодируем с REPORT, чтобы поймать MalformedInputException
                            byte[] rawBytes = Files.readAllBytes(path);
                            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(CodingErrorAction.REPORT)
                                    .onUnmappableCharacter(CodingErrorAction.REPORT);

                            String content = decoder.decode(ByteBuffer.wrap(rawBytes)).toString();

                            // Пропускаем тестовые файлы
                            if (content.contains("@Test") || content.contains("org.junit.Test")) {
                                return;
                            }

                            //  Удаляем строки package и import за O(n) (один проход по тексту)
                            StringBuilder cleaned = new StringBuilder(content.length());
                            boolean inBlockComment = false;
                            boolean inLineComment = false;
                            boolean inString = false;
                            boolean inChar = false;

                            for (int i = 0; i < content.length(); i++) {
                                char c = content.charAt(i);
                                char next = (i + 1 < content.length()) ? content.charAt(i + 1) : '\0';

                                // Логика пропуска комментариев и строк (чтобы не удалить package внутри строки)
                                if (inBlockComment) {
                                    if (c == '*' && next == '/') { inBlockComment = false; i++; }
                                } else if (inLineComment) {
                                    if (c == '\n' || c == '\r') { inLineComment = false; cleaned.append(c); }
                                } else if (inString) {
                                    if (c == '\\' && next != '\0') { i++; }
                                    else if (c == '"') { inString = false; }
                                } else if (inChar) {
                                    if (c == '\\' && next != '\0') { i++; }
                                    else if (c == '\'') { inChar = false; }
                                } else {
                                    if (c == '/' && next == '*') { inBlockComment = true; i++; }
                                    else if (c == '/' && next == '/') { inLineComment = true; i++; }
                                    else if (c == '"') { inString = true; }
                                    else if (c == '\'') { inChar = true; }

                                    // Если мы НЕ в комментарии и НЕ в строке, проверяем на package/import
                                    if (!inBlockComment && !inLineComment && !inString && !inChar) {
                                        if (c == 'p' && content.startsWith("package ", i)) {
                                            // Пропускаем до конца строки или ;
                                            while (i < content.length() && content.charAt(i) != ';' && content.charAt(i) != '\n') i++;
                                            if (i < content.length() && content.charAt(i) == ';') i++;
                                            continue;
                                        }
                                        if (c == 'i' && content.startsWith("import ", i)) {
                                            while (i < content.length() && content.charAt(i) != ';' && content.charAt(i) != '\n') i++;
                                            if (i < content.length() && content.charAt(i) == ';') i++;
                                            continue;
                                        }
                                    }
                                }
                                cleaned.append(c);
                            }

                            //  Удаляем символы с кодом < 33 в начале и конце текста (trim-like операция)
                            String processedText = cleaned.toString();
                            int start = 0;
                            while (start < processedText.length() && processedText.charAt(start) < 33) start++;

                            int end = processedText.length();
                            while (end > start && processedText.charAt(end - 1) < 33) end--;

                            processedText = processedText.substring(start, end);

                            // Рассчитываем размер в байтах полученного текста в UTF-8
                            int size = processedText.getBytes(StandardCharsets.UTF_8).length;

                            // Формируем относительный путь от src
                            String relativePath = srcRoot.relativize(path).toString();

                            results.add(new FileInfo(relativePath, size));

                        } catch (CharacterCodingException e) {
                            // Игнорируем файлы с некорректной кодировкой (MalformedInputException)
                        } catch (IOException e) {
                            // Игнорируем ошибки чтения
                        }
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Сортировка: сначала по размеру (возрастание), при равенстве — лексикографически по пути
        results.sort((a, b) -> {
            if (a.sizeInBytes != b.sizeInBytes) {
                return Integer.compare(a.sizeInBytes, b.sizeInBytes);
            }
            return a.relativePath.compareTo(b.relativePath);
        });

        // Вывод результатов
        for (FileInfo info : results) {
            System.out.println(info.sizeInBytes + " " + info.relativePath);
        }
    }
}

