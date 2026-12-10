package by.it.group510902.petrenko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("NewClassNamingConvention")
public class SourceScannerB {
    public static void main(String[] args) {
        // Корневая папка src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Result> results = new ArrayList<>();

        // Обход всех .java файлов
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> {
                        try {
                            // Чтение как ISO-8859-1 — исключает MalformedInputException
                            String text = new String(Files.readAllBytes(p),
                                    StandardCharsets.ISO_8859_1);

                            // Пропуск тестовых файлов
                            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                                return;
                            }

                            // Очистка текста и подсчёт размера
                            String cleaned = process(text);
                            byte[] bytes = cleaned.getBytes(StandardCharsets.UTF_8);

                            String relPath = root.relativize(p).toString();
                            results.add(new Result(relPath, bytes.length));
                        } catch (IOException e) {
                            // Файл не читается — пропускаем
                        }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Сортировка: по размеру, затем по пути
        results.sort(Comparator.comparingInt((Result r) -> r.size)
                .thenComparing(r -> r.path));

        // Вывод результатов
        for (Result r : results) {
            System.out.println(r.size + " " + r.path);
        }
    }

    private static String process(String text) {
        // Последовательная очистка: комментарии, импорты, пустые строки, trim
        String noComments = removeComments(text);
        String noImports  = removePackageAndImports(noComments);
        String noEmpty    = removeEmptyLines(noImports);
        return trimLowChars(noEmpty);
    }

    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length();
        int i = 0;
        // Удаление комментариев с учётом строковых литералов
        while (i < n) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';

            // Строковый литерал — копируем как есть до закрывающей кавычки
            if (c == '"') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {       // экранированный символ
                        sb.append(s.charAt(i));
                        i++;
                    } else if (d == '"') {
                        break;
                    }
                }
                continue;
            }

            // Символьный литерал
            if (c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char d = s.charAt(i);
                    sb.append(d);
                    i++;
                    if (d == '\\' && i < n) {
                        sb.append(s.charAt(i));
                        i++;
                    } else if (d == '\'') {
                        break;
                    }
                }
                continue;
            }

            // Однострочный комментарий — до конца строки
            if (c == '/' && next == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n') i++;
                sb.append(' ');                      // заменяем на пробел
                continue;
            }

            // Многострочный комментарий — до */
            if (c == '/' && next == '*') {
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                i += 2;                              // пропускаем */
                sb.append(' ');
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    // Удаляет строки, начинающиеся с package или import
    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;
            String line = text.substring(i, lineEnd);
            String trimmed = line.stripLeading();
            if (!trimmed.startsWith("package ") && !trimmed.startsWith("import ")) {
                sb.append(line).append('\n');
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    // Удаляет пустые строки (в которых после обрезки пробелов ничего нет)
    private static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) lineEnd = n;
            String line = text.substring(i, lineEnd);
            if (!line.strip().isEmpty()) {
                sb.append(line).append('\n');
            }
            i = lineEnd + 1;
        }
        return sb.toString();
    }

    // Обрезает символы с кодом <33 в начале и конце текста
    private static String trimLowChars(String s) {
        int start = 0, end = s.length();
        while (start < end && s.charAt(start) < 33) start++;
        while (end > start && s.charAt(end - 1) < 33) end--;
        return s.substring(start, end);
    }

    // Пара (путь, размер)
    private static class Result {
        final String path;
        final int size;
        Result(String path, int size) { this.path = path; this.size = size; }
    }
}