package by.it.group510902.kozak.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    // Одна запись результата: относительный путь и размер текста в байтах
    static class Item {
        String path;
        int size;

        Item(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        List<Item> items = new ArrayList<>();

        // Обходим src и все подкаталоги (только чтение)
        List<Path> files = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(srcPath)) {
            stream.filter(p -> p.toString().endsWith(".java"))
                    .filter(Files::isRegularFile)
                    .forEach(files::add);
        }

        for (Path file : files) {
            String text = readText(file);

            // Тесты пропускаем
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }

            // Порядок шагов такой же, как в задании
            text = removePackageAndImports(text);
            text = removeComments(text);
            text = trimLowChars(text);
            text = removeEmptyLines(text);

            int size = text.getBytes(StandardCharsets.UTF_8).length;
            String relative = srcPath.relativize(file).toString();
            items.add(new Item(relative, size));
        }

        // Сортировка: сначала по размеру, при равенстве - по пути
        items.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        for (Item item : items) {
            System.out.println(item.size + " " + item.path);
        }
    }

    // Читает файл и корректно обрабатывает MalformedInputException.
    // Пробуем несколько кодировок по очереди. В режиме REPORT декодер
    // не заменяет плохие байты, а выбрасывает исключение, и тогда мы
    // просто пробуем следующую кодировку.
    static String readText(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);

        Charset[] charsets = {
                StandardCharsets.UTF_8,
                Charset.forName("windows-1251"),
                StandardCharsets.ISO_8859_1   // эта кодировка принимает любые байты
        };

        for (Charset cs : charsets) {
            try {
                return cs.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
            } catch (CharacterCodingException e) {
                // MalformedInputException - наследник этого исключения,
                // эта кодировка не подошла, идём дальше
            }
        }

        // Сюда программа не должна дойти, но компилятор требует return
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    // Удаляет строки package и import за один проход по тексту: O(n)
    static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder();
        int start = 0;
        int n = text.length();

        while (start < n) {
            int end = text.indexOf('\n', start);
            if (end == -1) {
                end = n - 1; // последняя строка без \n
            }
            // строка от start до end включительно (вместе с переводом строки)
            String line = text.substring(start, end + 1);

            if (!isPackageOrImport(line)) {
                result.append(line);
            }
            start = end + 1;
        }
        return result.toString();
    }

    static boolean isPackageOrImport(String line) {
        int i = 0;
        while (i < line.length() && line.charAt(i) < 33) {
            i++;
        }
        return startsWithWord(line, i, "package") || startsWithWord(line, i, "import");
    }

    static boolean startsWithWord(String line, int pos, String word) {
        if (!line.startsWith(word, pos)) {
            return false;
        }
        int next = pos + word.length();
        return next < line.length() && line.charAt(next) < 33;
    }

    // Удаляет комментарии за один проход: O(n).
    // Нужно не удалить "//" внутри строк, например "http://site.ru",
    // поэтому строки и символы мы копируем целиком, не заглядывая внутрь.
    static String removeComments(String text) {
        StringBuilder result = new StringBuilder();
        int n = text.length();
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (text.startsWith("\"\"\"", i)) {
                // текстовый блок """ ... """ копируем целиком
                int j = i + 3;
                while (j < n && !text.startsWith("\"\"\"", j)) {
                    if (text.charAt(j) == '\\') {
                        j++; // пропускаем экранированный символ
                    }
                    j++;
                }
                j = Math.min(n, j + 3);
                result.append(text, i, j);
                i = j;

            } else if (c == '"' || c == '\'') {
                // строка "..." или символ '...' копируем целиком
                int j = i + 1;
                while (j < n && text.charAt(j) != c && text.charAt(j) != '\n') {
                    if (text.charAt(j) == '\\') {
                        j++; // пропускаем экранированный символ, например \" или \'
                    }
                    j++;
                }
                j = Math.min(n, j + 1); // захватываем закрывающую кавычку
                result.append(text, i, j);
                i = j;

            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                // однострочный комментарий: пропускаем всё до конца строки,
                // а сам символ \n оставляем
                i += 2;
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }

            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                // многострочный комментарий: пропускаем до */
                i += 2;
                while (i < n && !(text.charAt(i) == '*' && i + 1 < n && text.charAt(i + 1) == '/')) {
                    i++;
                }
                i += 2; // пропускаем сам */

            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    // Удаляет все символы с кодом < 33 в начале и в конце текста
    static String trimLowChars(String text) {
        int from = 0;
        int to = text.length();

        while (from < to && text.charAt(from) < 33) {
            from++;
        }
        while (to > from && text.charAt(to - 1) < 33) {
            to--;
        }
        return text.substring(from, to);
    }

    // Удаляет пустые строки (в них нет ни одного символа с кодом >= 33)
    static String removeEmptyLines(String text) {
        StringBuilder result = new StringBuilder();
        int start = 0;
        int n = text.length();

        while (start < n) {
            int end = text.indexOf('\n', start);
            if (end == -1) {
                end = n - 1;
            }

            boolean empty = true;
            for (int i = start; i <= end; i++) {
                if (text.charAt(i) >= 33) {
                    empty = false;
                    break;
                }
            }

            if (!empty) {
                result.append(text, start, end + 1);
            }
            start = end + 1;
        }
        return result.toString();
    }
}