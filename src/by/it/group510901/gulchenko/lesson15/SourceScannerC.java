package by.it.group510901.gulchenko.lesson15;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int LIMIT = 9;

    private static class SourceFile {
        private final String path;
        private final String text;
        private final List<String> copies = new ArrayList<>();

        SourceFile(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }

    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0;

        while (i < text.length()) {
            char current = text.charAt(i);

            // Содержимое строк, символов и текстовых блоков сохраняем.
            if (current == '"' || current == '\'') {
                String delimiter = text.startsWith("\"\"\"", i)
                        ? "\"\"\"" : String.valueOf(current);

                result.append(delimiter);
                i += delimiter.length();

                while (i < text.length()) {
                    if (text.charAt(i) == '\\') {
                        result.append(text.charAt(i++));

                        if (i < text.length()) {
                            result.append(text.charAt(i++));
                        }
                    } else if (text.startsWith(delimiter, i)) {
                        result.append(delimiter);
                        i += delimiter.length();
                        break;
                    } else {
                        result.append(text.charAt(i++));
                    }
                }

                continue;
            }

            if (current == '/' && i + 1 < text.length()) {
                char next = text.charAt(i + 1);

                if (next == '/') {
                    i += 2;

                    while (i < text.length()
                            && text.charAt(i) != '\n'
                            && text.charAt(i) != '\r') {
                        i++;
                    }

                    continue;
                }

                if (next == '*') {
                    i += 2;

                    while (i < text.length()) {
                        if (text.charAt(i) == '*'
                                && i + 1 < text.length()
                                && text.charAt(i + 1) == '/') {
                            i += 2;
                            break;
                        }

                        if (text.charAt(i) == '\n'
                                || text.charAt(i) == '\r') {
                            result.append(text.charAt(i));
                        }

                        i++;
                    }

                    continue;
                }
            }

            result.append(current);
            i++;
        }

        return result.toString();
    }

    private static boolean isDeclaration(String line, String keyword) {
        int length = keyword.length();

        return line.length() > length
                && line.startsWith(keyword)
                && Character.isWhitespace(line.charAt(length));
    }

    private static String processText(String text) {
        text = removeComments(text);
        StringBuilder result = new StringBuilder(text.length());

        for (String line : text.split("\n", -1)) {
            String trimmed = line.trim();

            if (isDeclaration(trimmed, "package")
                    || isDeclaration(trimmed, "import")) {
                continue;
            }

            for (int i = 0; i < line.length(); i++) {
                char current = line.charAt(i);

                if (current < 33) {
                    if (result.length() > 0
                            && result.charAt(result.length() - 1) != ' ') {
                        result.append(' ');
                    }
                } else {
                    result.append(current);
                }
            }

            // Перевод строки также превращается в один пробел.
            if (result.length() > 0
                    && result.charAt(result.length() - 1) != ' ') {
                result.append(' ');
            }
        }

        return result.toString().trim();
    }

    private static boolean areCopies(String first, String second) {
        if (Math.abs(first.length() - second.length()) > LIMIT) {
            return false;
        }

        // Убираем общий префикс и суффикс перед вычислением расстояния.
        int start = 0;
        int firstEnd = first.length();
        int secondEnd = second.length();

        while (start < firstEnd && start < secondEnd
                && first.charAt(start) == second.charAt(start)) {
            start++;
        }

        while (firstEnd > start && secondEnd > start
                && first.charAt(firstEnd - 1)
                == second.charAt(secondEnd - 1)) {
            firstEnd--;
            secondEnd--;
        }

        int n = firstEnd - start;
        int m = secondEnd - start;

        // Второй текст делаем более коротким для экономии памяти.
        if (n < m) {
            String tempText = first;
            first = second;
            second = tempText;

            int tempLength = n;
            n = m;
            m = tempLength;
        }

        if (m == 0) {
            return n <= LIMIT;
        }

        int infinity = LIMIT + 1;
        int[] previous = new int[m + 1];
        int[] current = new int[m + 1];

        Arrays.fill(previous, infinity);
        Arrays.fill(current, infinity);

        for (int j = 0; j <= Math.min(m, LIMIT); j++) {
            previous[j] = j;
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - LIMIT);
            int to = Math.min(m, i + LIMIT);

            current[0] = i <= LIMIT ? i : infinity;

            if (from > 1) {
                current[from - 1] = infinity;
            }

            int rowMinimum = current[0];

            for (int j = from; j <= to; j++) {
                int cost = first.charAt(start + i - 1)
                        == second.charAt(start + j - 1) ? 0 : 1;

                int deletion = previous[j] + 1;
                int insertion = current[j - 1] + 1;
                int replacement = previous[j - 1] + cost;

                current[j] = Math.min(
                        Math.min(deletion, insertion),
                        replacement
                );

                rowMinimum = Math.min(rowMinimum, current[j]);
            }

            if (to < m) {
                current[to + 1] = infinity;
            }

            if (rowMinimum > LIMIT) {
                return false;
            }

            int[] temp = previous;
            previous = current;
            current = temp;
        }

        return previous[m] <= LIMIT;
    }

    private static void readFile(Path file, Path src,
                                 List<SourceFile> results) {
        try {
            // Некорректные байты заменяются символом замены UTF-8.
            // MalformedInputException при таком чтении не возникает.
            String text = new String(
                    Files.readAllBytes(file),
                    StandardCharsets.UTF_8
            );

            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return;
            }

            results.add(new SourceFile(
                    src.relativize(file).toString(),
                    processText(text)
            ));
        } catch (IOException ignored) {
            // Продолжаем обработку остальных файлов.
        }
    }

    public static void main(String[] args) {
        Path src = Paths.get(System.getProperty("user.dir"), "src");
        List<SourceFile> files = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(src)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> readFile(path, src, files));
        } catch (IOException e) {
            System.err.println("Не удалось прочитать каталог src.");
            return;
        }

        files.sort(
                Comparator.comparingInt((SourceFile file) -> file.text.length())
                        .thenComparing(file -> file.path)
        );

        for (int i = 0; i < files.size(); i++) {
            SourceFile first = files.get(i);

            for (int j = i + 1; j < files.size(); j++) {
                SourceFile second = files.get(j);

                if (second.text.length() - first.text.length() > LIMIT) {
                    break;
                }

                if (areCopies(first.text, second.text)) {
                    first.copies.add(second.path);
                    second.copies.add(first.path);
                }
            }
        }

        files.sort(Comparator.comparing(file -> file.path));

        StringBuilder output = new StringBuilder();

        for (SourceFile file : files) {
            if (file.copies.isEmpty()) {
                continue;
            }

            file.copies.sort(String::compareTo);

            output.append(file.path).append('\n');

            for (String copy : file.copies) {
                output.append(copy).append('\n');
            }

            output.append('\n');
        }

        System.out.print(output);
    }
}