package by.it.group510902.vinnichuk.lesson15;

import java.io.File;
import java.io.IOException;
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

//ищем копии, все идущие подряд пробелы превращаем в один
//то есть файл это одна большая строка
//сравниваем по правилу Левенштейна: меньше 10 правок-копии
public class SourceScannerC {

    private static class FileData {
        final String relativePath;
        final String content;

        FileData(String relativePath, String content) {
            this.relativePath = relativePath;
            this.content = content;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath) || !Files.isDirectory(srcPath)) {
            return;
        }

        List<FileData> files = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .forEach(path -> processFile(path, srcPath, files));
        } catch (IOException e) {
            System.err.println("Ошибка обхода каталога: " + e.getMessage());
        }

        files.sort(Comparator.comparing(f -> f.relativePath));

        int n = files.size();
        List<List<String>> copies = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            copies.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            String s1 = files.get(i).content;
            for (int j = i + 1; j < n; j++) {
                String s2 = files.get(j).content;
                if (isCopy(s1, s2, 10)) {
                    copies.get(i).add(files.get(j).relativePath);
                    copies.get(j).add(files.get(i).relativePath);
                }
            }
        }

        for (int i = 0; i < n; i++) {
            if (!copies.get(i).isEmpty()) {
                System.out.println(files.get(i).relativePath);
                for (String copyPath : copies.get(i)) {
                    System.out.println(copyPath);
                }
            }
        }
    }

    //схлопываем все пробелы/переносы в один пробел и обрезаем края
    //сохраняется пара: относительный путь и очищенная строка
    private static void processFile(Path file, Path root, List<FileData> files) {
        String content = readFileIgnoringErrors(file);
        if (content == null) {
            return;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String withoutComments = removeComments(content);
        String withoutHeaders = removePackageAndImports(withoutComments);
        String normalized = normalizeSpaces(withoutHeaders).trim();

        String relativePath = root.relativize(file).toString();
        //пара(относительный путь, очищенная строка кода)
        files.add(new FileData(relativePath, normalized));
    }

    private static String readFileIgnoringErrors(Path path) {
        try {
            byte[] bytes = Files.readAllBytes(path);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String removeComments(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        boolean inString = false;
        boolean inChar = false;

        while (i < n) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i += 2;
                    continue;
                }
                if (c == '"') {
                    inString = false;
                }
                i++;
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i += 2;
                    continue;
                }
                if (c == '\'') {
                    inChar = false;
                }
                i++;
            } else {
                if (c == '"') {
                    inString = true;
                    sb.append(c);
                    i++;
                } else if (c == '\'') {
                    inChar = true;
                    sb.append(c);
                    i++;
                } else if (c == '/' && next == '/') {
                    i += 2;
                    while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                        i++;
                    }
                } else if (c == '/' && next == '*') {
                    i += 2;
                    while (i + 1 < n && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) {
                        i++;
                    }
                    i += 2;
                } else {
                    sb.append(c);
                    i++;
                }
            }
        }
        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        while (i < n) {
            int lineEnd = text.indexOf('\n', i);
            if (lineEnd == -1) {
                lineEnd = n;
            } else {
                lineEnd++;
            }

            int j = i;
            while (j < lineEnd && text.charAt(j) <= ' ' && text.charAt(j) != '\n' && text.charAt(j) != '\r') {
                j++;
            }

            boolean isPackage = text.startsWith("package ", j) || text.startsWith("package\t", j);
            boolean isImport = text.startsWith("import ", j) || text.startsWith("import\t", j);

            if (!isPackage && !isImport) {
                sb.append(text, i, lineEnd);
            }

            i = lineEnd;
        }

        return sb.toString();
    }

    //любая последовательность символов на 1 пробел
    private static String normalizeSpaces(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        boolean prevSpace = false;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!prevSpace) {
                    sb.append(' ');
                    prevSpace = true;
                }
            } else {
                sb.append(c);
                prevSpace = false;
            }
        }
        return sb.toString();
    }

    //алгоритм Левенштейна
    private static boolean isCopy(String s1, String s2, int threshold) {
        int n = s1.length();
        int m = s2.length();

        //1. разница длин строк >= 10, сразу нет
        if (Math.abs(n - m) >= threshold) {
            return false;
        }
        //полностью совпадают
        if (s1.equals(s2)) {
            return true;
        }

        //2. отрезаем одинаковое начало и конец
        //запускаем алгоритм только на различающейся середине
        int prefixLen = 0;
        int minLen = Math.min(n, m);
        while (prefixLen < minLen && s1.charAt(prefixLen) == s2.charAt(prefixLen)) {
            prefixLen++;
        }

        int suffixLen = 0;
        while (suffixLen < minLen - prefixLen && s1.charAt(n - 1 - suffixLen) == s2.charAt(m - 1 - suffixLen)) {
            suffixLen++;
        }

        int len1 = n - prefixLen - suffixLen;
        int len2 = m - prefixLen - suffixLen;

        if (len1 == 0) {
            return len2 < threshold;
        }
        if (len2 == 0) {
            return len1 < threshold;
        }
        if (Math.abs(len1 - len2) >= threshold) {
            return false;
        }

        if (len1 > len2) {
            String tmp = s1;
            s1 = s2;
            s2 = tmp;
            int tmpLen = len1;
            len1 = len2;
            len2 = tmpLen;
        }

        //3. считаем только узкую диагональную
        int k = threshold - 1;
        int[] prev = new int[len1 + 1];
        int[] curr = new int[len1 + 1];

        for (int i = 0; i <= len1; i++) {
            prev[i] = i;
        }

        for (int j = 1; j <= len2; j++) {
            char c2 = s2.charAt(prefixLen + j - 1);
            int from = Math.max(1, j - k);
            int to = Math.min(len1, j + k);

            if (from > 1) {
                curr[from - 1] = threshold;
            }
            curr[0] = j;

            int minInRow = threshold;

            for (int i = from; i <= to; i++) {
                char c1 = s1.charAt(prefixLen + i - 1);
                int cost = (c1 == c2) ? 0 : 1;
                int val = Math.min(
                        Math.min(curr[i - 1] + 1, prev[i] + 1),
                        prev[i - 1] + cost
                );
                curr[i] = val;
                if (val < minInRow) {
                    minInRow = val;
                }
            }

            if (to < len1) {
                curr[to + 1] = threshold;
            }

            //досрочный выход: если даже минимум в строке >= 10, то в конце точно будет >= 10
            if (minInRow >= threshold) {
                return false;
            }

            int[] swap = prev;
            prev = curr;
            curr = swap;
        }

        return prev[len1] < threshold;
    }
}

