package by.it.group510902.kozak.lesson15;
import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    // копии - это тексты, где правок меньше 10, то есть не больше 9
    private static final int MAX = 9;

    // информация об одном файле
    private static class FileInfo {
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
        List<FileInfo> files = readFiles(Path.of(src));

        findCopies(files);

        // выводим файлы с копиями по алфавиту
        files.sort(Comparator.comparing(f -> f.path));
        for (FileInfo file : files) {
            if (file.copies.isEmpty()) {
                continue;
            }
            System.out.println(file.path);
            file.copies.sort(Comparator.naturalOrder());
            for (String copy : file.copies) {
                System.out.println("    " + copy);
            }
        }
    }

    private static List<FileInfo> readFiles(Path root) {
        List<FileInfo> files = new ArrayList<>();

        try (Stream<Path> stream = Files.walk(root)) {
            List<Path> paths = stream.toList();

            for (Path path : paths) {
                if (!Files.isRegularFile(path) || !path.toString().endsWith(".java")) {
                    continue;
                }

                try {
                    String text;
                    try {
                        text = Files.readString(path, StandardCharsets.UTF_8);
                    } catch (MalformedInputException e) {
                        // файл не в UTF-8: эта кодировка принимает любые байты
                        text = Files.readString(path, StandardCharsets.ISO_8859_1);
                    }

                    // тесты пропускаем
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        continue;
                    }

                    text = removeComments(text);
                    text = removePackageAndImports(text);
                    text = collapseSpaces(text).trim();

                    files.add(new FileInfo(root.relativize(path).toString(), text));
                } catch (IOException e) {
                    System.out.println("Не удалось прочитать файл: " + path);
                }
            }
        } catch (IOException e) {
            System.out.println("Не удалось открыть каталог: " + root);
        }

        return files;
    }

    private static void findCopies(List<FileInfo> files) {
        // сортируем по длине, чтобы не сравнивать слишком разные тексты
        files.sort(Comparator.comparingInt(f -> f.text.length()));

        for (int i = 0; i < files.size(); i++) {
            FileInfo a = files.get(i);

            for (int j = i + 1; j < files.size(); j++) {
                FileInfo b = files.get(j);

                // дальше тексты только длиннее, копий там уже не будет
                if (b.text.length() - a.text.length() > MAX) {
                    break;
                }

                if (isCopy(a.text, b.text)) {
                    a.copies.add(b.path);
                    b.copies.add(a.path);
                }
            }
        }
    }

    // расстояние Левенштейна, но считаем только полосу шириной MAX
    // возле диагонали: O(n * MAX) вместо O(n * m). a не длиннее b
    private static boolean isCopy(String a, String b) {
        // одинаковое начало и конец на расстояние не влияют
        int start = 0;
        int endA = a.length();
        int endB = b.length();
        while (start < endA && a.charAt(start) == b.charAt(start)) {
            start++;
        }
        while (endA > start && endB > start && a.charAt(endA - 1) == b.charAt(endB - 1)) {
            endA--;
            endB--;
        }

        int n = endA - start;
        int m = endB - start;
        int tooBig = MAX + 1;

        // храним только две строки таблицы
        int[] prev = new int[m + 1];
        int[] cur = new int[m + 1];
        for (int j = 0; j <= m; j++) {
            prev[j] = Math.min(j, tooBig);
        }

        for (int i = 1; i <= n; i++) {
            int from = Math.max(1, i - MAX);
            int to = Math.min(m, i + MAX);

            cur[from - 1] = (from == 1) ? Math.min(i, tooBig) : tooBig;
            int best = cur[from - 1];

            for (int j = from; j <= to; j++) {
                int cost = a.charAt(start + i - 1) == b.charAt(start + j - 1) ? 0 : 1;
                int value = Math.min(prev[j - 1] + cost,
                        Math.min(prev[j], cur[j - 1]) + 1);
                cur[j] = Math.min(value, tooBig);
                best = Math.min(best, cur[j]);
            }

            if (to < m) {
                cur[to + 1] = tooBig;
            }
            // во всей строке уже больше MAX - дальше можно не считать
            if (best > MAX) {
                return false;
            }

            int[] temp = prev;
            prev = cur;
            cur = temp;
        }

        return prev[m] <= MAX;
    }

    // один проход по тексту, поэтому сложность O(n)
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder();
        int n = text.length();
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (text.startsWith("//", i)) {
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (text.startsWith("/*", i)) {
                int end = text.indexOf("*/", i + 2);
                i = (end == -1) ? n : end + 2;
            } else if (c == '"' || c == '\'') {
                // строки и символы копируем целиком
                sb.append(c);
                i++;
                while (i < n && text.charAt(i) != c) {
                    if (text.charAt(i) == '\\' && i + 1 < n) {
                        sb.append(text.charAt(i));
                        i++;
                    }
                    sb.append(text.charAt(i));
                    i++;
                }
                if (i < n) {
                    sb.append(c);
                    i++;
                }
            } else {
                sb.append(c);
                i++;
            }
        }

        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder();

        for (String line : text.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append("\n");
        }

        return sb.toString();
    }

    // каждую группу символов с кодом < 33 заменяем одним пробелом
    private static String collapseSpaces(String text) {
        StringBuilder sb = new StringBuilder();
        boolean wasSpace = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!wasSpace) {
                    sb.append(' ');
                }
                wasSpace = true;
            } else {
                sb.append(c);
                wasSpace = false;
            }
        }

        return sb.toString();
    }
}