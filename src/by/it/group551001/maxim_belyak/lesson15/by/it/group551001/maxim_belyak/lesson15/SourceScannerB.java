package by.it.group551001.maxim_belyak.lesson15;


import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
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

    static class FileInfo {
        String path;
        int size;

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Paths.get(src);
        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(root)) {

            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {

                        try {
                            // Читаем исходные байты
                            byte[] bytes = Files.readAllBytes(path);

                            // Строго декодируем UTF-8
                            String text = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(CodingErrorAction.REPORT)
                                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                                    .decode(ByteBuffer.wrap(bytes))
                                    .toString();

                            // Исключаем тестовые файлы
                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Удаляем package и import
                            text = removePackageAndImports(text);

                            // Удаляем комментарии
                            text = removeComments(text);

                            // Удаляем управляющие символы по краям
                            text = trimControlCharacters(text);

                            // Удаляем пустые строки
                            text = removeEmptyLines(text);

                            // Считаем размер в UTF-8 байтах
                            int size = text.getBytes(StandardCharsets.UTF_8).length;

                            // Относительный путь от src
                            String relativePath = root.relativize(path).toString();

                            results.add(new FileInfo(relativePath, size));

                        } catch (CharacterCodingException e) {
                            // Файл содержит некорректную последовательность UTF-8
                        } catch (IOException e) {
                            System.err.println("Ошибка чтения: " + path);
                        }
                    });

        } catch (IOException e) {
            System.err.println("Ошибка обхода каталога src: " + e.getMessage());
            return;
        }

        // Сортировка: размер, затем путь
        results.sort(
                Comparator.comparingInt((FileInfo f) -> f.size)
                        .thenComparing(f -> f.path)
        );

        // Вывод результатов
        for (FileInfo file : results) {
            System.out.println(file.size + " " + file.path);
        }
    }

    // Удаление package и import
    private static String removePackageAndImports(String text) {

        StringBuilder result = new StringBuilder();

        int start = 0;

        while (start < text.length()) {

            int end = text.indexOf('\n', start);

            if (end == -1) {
                end = text.length();
            }

            String line = text.substring(start, end);
            String trimmed = line.trim();

            boolean isPackage = startsWithKeyword(trimmed, "package");
            boolean isImport = startsWithKeyword(trimmed, "import");

            if (!isPackage && !isImport) {
                result.append(line);
            }

            if (end < text.length()) {
                result.append('\n');
            }

            start = end + 1;
        }

        return result.toString();
    }

    private static boolean startsWithKeyword(String text, String keyword) {

        if (!text.startsWith(keyword)) {
            return false;
        }

        if (text.length() == keyword.length()) {
            return true;
        }

        char next = text.charAt(keyword.length());

        return Character.isWhitespace(next) || next == ';';
    }

    // Удаление комментариев с учетом строковых литералов
    private static String removeComments(String text) {

        StringBuilder result = new StringBuilder();

        final int NORMAL = 0;
        final int STRING = 1;
        final int CHARACTER = 2;
        final int LINE_COMMENT = 3;
        final int BLOCK_COMMENT = 4;
        final int TEXT_BLOCK = 5;

        int state = NORMAL;
        int i = 0;

        while (i < text.length()) {

            char c = text.charAt(i);
            char next = i + 1 < text.length()
                    ? text.charAt(i + 1) : '\0';

            if (state == NORMAL) {

                // Начало обычной строки
                if (c == '"') {

                    if (i + 2 < text.length()
                            && text.charAt(i + 1) == '"'
                            && text.charAt(i + 2) == '"') {

                        result.append("\"\"\"");
                        i += 3;
                        state = TEXT_BLOCK;
                        continue;
                    }

                    result.append(c);
                    state = STRING;
                }

                // Начало символьного литерала
                else if (c == '\'') {
                    result.append(c);
                    state = CHARACTER;
                }

                // Однострочный комментарий
                else if (c == '/' && next == '/') {
                    state = LINE_COMMENT;
                    i += 2;
                    continue;
                }

                // Многострочный комментарий
                else if (c == '/' && next == '*') {
                    state = BLOCK_COMMENT;
                    i += 2;
                    continue;
                }

                else {
                    result.append(c);
                }
            }

            else if (state == STRING) {

                result.append(c);

                if (c == '\\' && i + 1 < text.length()) {
                    result.append(text.charAt(++i));
                } else if (c == '"') {
                    state = NORMAL;
                }
            }

            else if (state == CHARACTER) {

                result.append(c);

                if (c == '\\' && i + 1 < text.length()) {
                    result.append(text.charAt(++i));
                } else if (c == '\'') {
                    state = NORMAL;
                }
            }

            else if (state == TEXT_BLOCK) {

                if (c == '\\' && i + 1 < text.length()) {
                    result.append(c);
                    result.append(text.charAt(++i));
                }

                else if (c == '"'
                        && i + 2 < text.length()
                        && text.charAt(i + 1) == '"'
                        && text.charAt(i + 2) == '"') {

                    result.append("\"\"\"");
                    i += 2;
                    state = NORMAL;
                }

                else {
                    result.append(c);
                }
            }

            else if (state == LINE_COMMENT) {

                if (c == '\n') {
                    result.append(c);
                    state = NORMAL;
                }
            }

            else if (state == BLOCK_COMMENT) {

                if (c == '*' && next == '/') {
                    state = NORMAL;
                    i++;
                }

                else if (c == '\n' || c == '\r') {
                    result.append(c);
                }
            }

            i++;
        }

        return result.toString();
    }

    // Удаление символов с кодом меньше 33 по краям
    private static String trimControlCharacters(String text) {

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

    // Удаление пустых строк
    private static String removeEmptyLines(String text) {

        StringBuilder result = new StringBuilder();

        int start = 0;

        while (start < text.length()) {

            int end = text.indexOf('\n', start);

            if (end == -1) {
                end = text.length();
            }

            String line = text.substring(start, end);

            boolean empty = true;

            for (int i = 0; i < line.length(); i++) {
                if (line.charAt(i) > 32) {
                    empty = false;
                    break;
                }
            }

            if (!empty) {
                if (result.length() > 0) {
                    result.append('\n');
                }

                result.append(line);
            }

            start = end + 1;
        }

        return result.toString();
    }
}
