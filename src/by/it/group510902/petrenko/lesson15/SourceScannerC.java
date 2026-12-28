package by.it.group510902.petrenko.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

@SuppressWarnings("NewClassNamingConvention")
public class SourceScannerC {

    private static final int MAX_EDITS = 9;

    public static void main(String[] args) {
        // Корневая папка src
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<TextFile> files = new ArrayList<>();

        // Обход и очистка файлов
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java"))
                    .limit(1000) // Ограничение на количество файлов
                    .forEach(p -> {
                        try {
                            // Ограничение на размер файла (100 КБ)
                            if (Files.size(p) > 100 * 1024) return;

                            String raw = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
                            if (raw.contains("@Test") || raw.contains("org.junit.Test")) return;

                            String cleaned = process(raw);
                            String relPath = root.relativize(p).toString();
                            if (!cleaned.isEmpty()) {
                                files.add(new TextFile(relPath, cleaned));
                            }
                        } catch (IOException ignored) { }
                    });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Сортировка по длине для быстрого отсева
        files.sort(Comparator.comparingInt(tf -> tf.text.length()));

        TreeMap<String, TreeSet<String>> copies = new TreeMap<>();
        int n = files.size();

        // Поиск копий
        for (int i = 0; i < n; i++) {
            TextFile a = files.get(i);
            int lenA = a.text.length();

            for (int j = i + 1; j < n; j++) {
                TextFile b = files.get(j);
                int lenB = b.text.length();

                // Отсев по длине
                if (lenB - lenA > MAX_EDITS) break;

                // Быстрый отсев по первым 50 символам
                if (!hasCommonPrefix(a.text, b.text)) continue;

                // Проверка через расстояние Левенштейна
                int d = levenshteinBounded(a.text, b.text, MAX_EDITS);
                if (d <= MAX_EDITS) {
                    copies.computeIfAbsent(a.path, k -> new TreeSet<>()).add(b.path);
                    copies.computeIfAbsent(b.path, k -> new TreeSet<>()).add(a.path);
                }
            }
        }

        // Вывод результатов
        StringBuilder out = new StringBuilder();
        for (var e : copies.entrySet()) {
            out.append(e.getKey()).append('\n');
            for (String c : e.getValue()) out.append(c).append('\n');
        }
        System.out.print(out);
    }

    private static String process(String text) {
        // Очистка: комментарии -> импорты -> замена символов <33 -> trim
        String noComments = removeComments(text);
        String noImports  = removePackageAndImports(noComments);
        String singleLine = collapseLowChars(noImports);
        return singleLine.trim();
    }

    private static String removeComments(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length(), i = 0;
        // Удаление комментариев с учётом строковых литералов
        while (i < n) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';

            if (c == '"' || c == '\'') {
                char quote = c;
                sb.append(c); i++;
                while (i < n) {
                    char d = s.charAt(i);
                    sb.append(d); i++;
                    if (d == '\\' && i < n) { sb.append(s.charAt(i)); i++; }
                    else if (d == quote) break;
                }
                continue;
            }
            if (c == '/' && next == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n') i++;
                sb.append(' ');
                continue;
            }
            if (c == '/' && next == '*') {
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                if (i + 1 < n) i += 2; else i = n;
                sb.append(' ');
                continue;
            }
            sb.append(c); i++;
        }
        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int i = 0, n = text.length();
        // Построчное удаление package и import
        while (i < n) {
            int e = text.indexOf('\n', i);
            if (e == -1) e = n;
            String line = text.substring(i, e);
            String t = line.stripLeading();
            if (!t.startsWith("package ") && !t.startsWith("import "))
                sb.append(line).append('\n');
            i = e + 1;
        }
        return sb.toString();
    }

    private static String collapseLowChars(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean inSpace = false;
        // Замена последовательностей символов <33 на один пробел
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 33) {
                if (!inSpace) {
                    sb.append(' ');
                    inSpace = true;
                }
            } else {
                sb.append(c);
                inSpace = false;
            }
        }
        return sb.toString();
    }

    private static boolean hasCommonPrefix(String a, String b) {
        int minLen = Math.min(50, Math.min(a.length(), b.length()));
        int mismatches = 0;
        // Сравнение первых 50 символов
        for (int i = 0; i < minLen; i++) {
            if (a.charAt(i) != b.charAt(i)) {
                mismatches++;
                if (mismatches > MAX_EDITS) return false;
            }
        }
        return true;
    }

    private static int levenshteinBounded(String a, String b, int max) {
        int n = a.length(), m = b.length();
        if (Math.abs(n - m) > max) return max + 1;

        int[] prev = new int[m + 1];
        int[] cur  = new int[m + 1];
        for (int j = 0; j <= m; j++) prev[j] = j;

        // Вычисление расстояния Левенштейна с отсечением
        for (int i = 1; i <= n; i++) {
            cur[0] = i;
            int rowMin = cur[0];
            char ca = a.charAt(i - 1);
            for (int j = 1; j <= m; j++) {
                int cost = (ca == b.charAt(j - 1)) ? 0 : 1;
                cur[j] = Math.min(Math.min(prev[j] + 1, cur[j - 1] + 1), prev[j - 1] + cost);
                if (cur[j] < rowMin) rowMin = cur[j];
            }
            if (rowMin > max) return max + 1;
            int[] t = prev; prev = cur; cur = t;
        }
        return prev[m];
    }

    private static class TextFile {
        final String path;
        final String text;
        TextFile(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }
}