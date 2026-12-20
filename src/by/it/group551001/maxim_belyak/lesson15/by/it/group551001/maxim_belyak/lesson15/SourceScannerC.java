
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

public class SourceScannerC {

    private static final int LIMIT = 10;
    private static final int INF = 10;

    static class FileInfo {
        String path;
        String text;
        List<String> copies = new ArrayList<>();

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    public static void main(String[] args) {

        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        Path root = Paths.get(src);
        List<FileInfo> files = new ArrayList<>();

        // 1. Поиск и обработка файлов
        try (Stream<Path> paths = Files.walk(root)) {

            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(path -> {

                        try {
                            byte[] bytes = Files.readAllBytes(path);

                            String text = StandardCharsets.UTF_8.newDecoder()
                                    .onMalformedInput(CodingErrorAction.REPORT)
                                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                                    .decode(ByteBuffer.wrap(bytes))
                                    .toString();

                            // Исключаем тесты
                            if (text.contains("@Test")
                                    || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Удаляем package и import
                            text = removePackageAndImports(text);

                            // Удаляем комментарии
                            text = removeComments(text);

                            // Заменяем последовательности символов < 33 пробелом
                            text = normalizeWhitespace(text);

                            // Удаляем пробелы по краям
                            text = text.trim();

                            String relativePath =
                                    root.relativize(path).toString();

                            files.add(new FileInfo(relativePath, text));

                        } catch (CharacterCodingException e) {
                            // Пропускаем файл с некорректным UTF-8
                        } catch (IOException e) {
                            System.err.println("Ошибка чтения: " + path);
                        }
                    });

        } catch (IOException e) {
            System.err.println("Ошибка обхода каталога: " + e.getMessage());
            return;
        }

        // 2. Сортируем файлы лексикографически по путям
        files.sort(Comparator.comparing(f -> f.path));

        // 3. Сравниваем все пары файлов
        for (int i = 0; i < files.size(); i++) {

            FileInfo first = files.get(i);

            for (int j = i + 1; j < files.size(); j++) {

                FileInfo second = files.get(j);

                // Быстрая проверка разницы длин
                if (Math.abs(first.text.length()
                        - second.text.length()) >= LIMIT) {
                    continue;
                }

                // Проверяем расстояние Левенштейна
                if (levenshtein(first.text, second.text) < LIMIT) {

                    first.copies.add(second.path);
                    second.copies.add(first.path);
                }
            }
        }

        // 4. Вывод результатов
        for (FileInfo file : files) {

            if (!file.copies.isEmpty()) {

                System.out.println(file.path);

                for (String copy : file.copies) {
                    System.out.println(copy);
                }
            }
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

            boolean isPackage =
                    startsWithKeyword(trimmed, "package");

            boolean isImport =
                    startsWithKeyword(trimmed, "import");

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

    private static boolean startsWithKeyword(
            String text, String keyword) {

        if (!text.startsWith(keyword)) {
            return false;
        }

        if (text.length() == keyword.length()) {
            return true;
        }

        char next = text.charAt(keyword.length());

        return Character.isWhitespace(next) || next == ';';
    }

    // Удаление комментариев
    private static String removeComments(String text) {

        StringBuilder result = new StringBuilder();

        final int NORMAL = 0;
        final int STRING = 1;
        final int CHARACTER = 2;
        final int LINE_COMMENT = 3;
        final int BLOCK_COMMENT = 4;
        final int TEXT_BLOCK = 5;

        int state = NORMAL;

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            char next = i + 1 < text.length()
                    ? text.charAt(i + 1) : '\0';

            if (state == NORMAL) {

                if (c == '"') {

                    if (i + 2 < text.length()
                            && text.charAt(i + 1) == '"'
                            && text.charAt(i + 2) == '"') {

                        result.append("\"\"\"");
                        i += 2;
                        state = TEXT_BLOCK;
                        continue;
                    }

                    result.append(c);
                    state = STRING;
                } else if (c == '\'') {
                    result.append(c);
                    state = CHARACTER;
                } else if (c == '/' && next == '/') {
                    state = LINE_COMMENT;
                    i++;
                } else if (c == '/' && next == '*') {
                    state = BLOCK_COMMENT;
                    i++;
                } else {
                    result.append(c);
                }
            } else if (state == STRING) {

                result.append(c);

                if (c == '\\' && i + 1 < text.length()) {
                    result.append(text.charAt(++i));
                } else if (c == '"') {
                    state = NORMAL;
                }
            } else if (state == CHARACTER) {

                result.append(c);

                if (c == '\\' && i + 1 < text.length()) {
                    result.append(text.charAt(++i));
                } else if (c == '\'') {
                    state = NORMAL;
                }
            } else if (state == TEXT_BLOCK) {

                if (c == '\\' && i + 1 < text.length()) {
                    result.append(c);
                    result.append(text.charAt(++i));
                } else if (c == '"'
                        && i + 2 < text.length()
                        && text.charAt(i + 1) == '"'
                        && text.charAt(i + 2) == '"') {

                    result.append("\"\"\"");
                    i += 2;
                    state = NORMAL;
                } else {
                    result.append(c);
                }
            } else if (state == LINE_COMMENT) {

                if (c == '\n') {
                    result.append(c);
                    state = NORMAL;
                }
            } else if (state == BLOCK_COMMENT) {

                if (c == '*' && next == '/') {
                    state = NORMAL;
                    i++;
                } else if (c == '\n' || c == '\r') {
                    result.append(c);
                }
            }
        }

        return result.toString();
    }

    // Замена последовательностей символов < 33 одним пробелом
    private static String normalizeWhitespace(String text) {

        StringBuilder result = new StringBuilder();

        boolean previousWhitespace = false;

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            if (c < 33) {

                if (!previousWhitespace) {
                    result.append(' ');
                    previousWhitespace = true;
                }
            } else {
                result.append(c);
                previousWhitespace = false;
            }
        }

        return result.toString();
    }

    // Расстояние Левенштейна с ограничением LIMIT

    private static int levenshtein(String a, String b) {

        int n = a.length();
        int m = b.length();

        // Расстояние не может быть меньше разницы длин
        if (Math.abs(n - m) >= LIMIT) {
            return INF;
        }

        // Держим более короткую строку по вертикали
        if (n > m) {
            String temp = a;
            a = b;
            b = temp;

            n = a.length();
            m = b.length();
        }

        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];

        // Заполняем предыдущую строку значением INF
        for (int j = 0; j <= m; j++) {
            previous[j] = INF;
        }

        // Начальная строка матрицы
        for (int j = 0; j <= Math.min(m, LIMIT - 1); j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= n; i++) {

            // Вычисляем только диагональную полосу
            int from = Math.max(1, i - LIMIT + 1);
            int to = Math.min(m, i + LIMIT - 1);

            // Левая граница
            current[0] = i < LIMIT ? i : INF;

            if (from > 1) {
                current[from - 1] = INF;
            }

            // Правая граница
            if (to < m) {
                current[to + 1] = INF;
            }

            int rowMin = INF;

            for (int j = from; j <= to; j++) {

                int cost = a.charAt(i - 1) == b.charAt(j - 1)
                        ? 0 : 1;

                int deletion = previous[j] + 1;
                int insertion = current[j - 1] + 1;
                int replacement = previous[j - 1] + cost;

                int value = Math.min(
                        Math.min(deletion, insertion),
                        replacement
                );

                current[j] = Math.min(value, INF);

                rowMin = Math.min(rowMin, current[j]);
            }

            // Дальше искать бессмысленно
            if (rowMin >= LIMIT) {
                return INF;
            }

            // Меняем массивы местами
            int[] temp = previous;
            previous = current;
            current = temp;
        }

        return previous[m];
    }
}
