package by.it.group510902.mikhnovets.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

public class SourceScannerA {
    public static void main(String[] args) throws IOException {
        printSizes(false);
    }

    static void scan(BiConsumer<String, String> action) throws IOException { //поиск и чтение, содержимое и путь
        Path root = Path.of(System.getProperty("user.dir"), "src"); //просто добавл срс к рабочему каталогу

        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(path -> path.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        String text;
                        try {
                            text = Files.readString(path, StandardCharsets.UTF_8);
                        } catch (IOException e) {
                            // Пропускаем нечитаемый файл, в том числе с ошибкой UTF-8.
                            return;
                        }

                        if (!text.contains("@Test") && !text.contains("org.junit.Test")) {
                            action.accept(root.relativize(path).toString(), text); //путь от срс
                        }
                    });
        }
    }

    // Пропускаем литерал целиком, чтобы, например, "//" внутри строки
    // не воспринималось как начало комментария.
    private static int literalEnd(String text, int start) { //старт - индекс открывающейся кавычки
        char quote = text.charAt(start);
        boolean block = text.startsWith("\"\"\"", start); //проверка на три двойнве кавычки
        int i = start + (block ? 3 : 1);

        while (i < text.length()) {
            if (text.charAt(i) == '\\') {
                i = Math.min(i + 2, text.length()); //пропуск слеш + след символ
            } else if (block && text.startsWith("\"\"\"", i)) {
                return i + 3;
            } else if (!block && text.charAt(i) == quote) {
                return i + 1;
            } else {
                i++;
            }
        }
        return i;
    }

    static String clean(String text, boolean removeComments) {
        StringBuilder result = new StringBuilder(text.length()); //буфер для рез
        boolean declaration = false; //удалять или нет
        int lineStart = 0;
        int i = 0; //ставим индекс чтения в тексте

        while (i < text.length()) {
            int start = i;
            char ch = text.charAt(i); //нач символ

            if (ch == '"' || ch == '\'') {
                i = literalEnd(text, i); //индекс после кавычек
            } else if (text.startsWith("//", i)) {
                i += 2;
                while (i < text.length() && text.charAt(i) != '\n'
                        && text.charAt(i) != '\r') {
                    i++;
                }
                if (removeComments) continue; //если тру то не  копируем в результат
            } else if (text.startsWith("/*", i)) {
                int end = text.indexOf("*/", i + 2);
                i = end < 0 ? text.length() : end + 2;
                if (removeComments) continue;
            } else if (Character.isJavaIdentifierStart(ch)) {
                i++;
                while (i < text.length() && Character.isJavaIdentifierPart(text.charAt(i))) {
                    i++;
                }
                String word = text.substring(start, i); //вырезаем слово целиком
                if (word.equals("package") || word.equals("import")) {
                    declaration = true;
                }
            } else if (declaration && ch == ';') {
                declaration = false;
                i++; //просто перегпрыгиваем

                // Если объявление занимало отдельную строку, удаляем и её перевод.
                int end = i; //ищем где заканчивается хвост пропуская пробелы и табы
                while (end < text.length() && (text.charAt(end) == ' '
                        || text.charAt(end) == '\t')) {
                    end++;
                }
                if (end == text.length() || text.charAt(end) == '\r'
                        || text.charAt(end) == '\n') {
                    int pos = result.length(); //тек длина буфера
                    while (pos > lineStart && result.charAt(pos - 1) <= ' ') pos--;
                    if (pos == lineStart) {
                        result.setLength(lineStart);
                        i = end;
                        if (i < text.length() && text.charAt(i) == '\r') i++; //съедаем пустые строки
                        if (i < text.length() && text.charAt(i) == '\n') i++;
                    }
                }
                continue;
            } else {
                i++;
            }

            if (!declaration) {
                result.append(text, start, i);
                if (ch == '\r' || ch == '\n') lineStart = result.length();
            }
        }
        return result.toString().trim();
    }

    private static class FileSize {
        final String path;
        final int bytes;

        FileSize(String path, int bytes) {
            this.path = path;
            this.bytes = bytes;
        }
    }

    static void printSizes(boolean removeComments) throws IOException { //вес файлов с учётом очистки
        List<FileSize> files = new ArrayList<>();

        scan((path, source) -> {
            String text = clean(source, removeComments);
            if (removeComments) text = SourceScannerB.removeEmptyLines(text);
            files.add(new FileSize(path, text.getBytes(StandardCharsets.UTF_8).length));
        });

        files.sort(Comparator.comparingInt((FileSize f) -> f.bytes)
                .thenComparing(f -> f.path));
        for (FileSize file : files) {
            System.out.println(file.bytes + " " + file.path);
        }
    }
}