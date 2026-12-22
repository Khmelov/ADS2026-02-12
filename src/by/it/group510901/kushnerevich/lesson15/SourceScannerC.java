package by.it.group510901.kushnerevich.lesson15;

import java.io.IOException;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class SourceScannerC {

    // если расстояние Левенштейна между текстами < 10 - считаем копиями
    private static final int LIMIT = 10;

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + java.io.File.separator + "src" + java.io.File.separator;
        Path srcPath = Paths.get(src);

        List<FileInfo> files = new ArrayList<>();

        // рекурсивно обходим src и обрабатываем каждый .java
        try (Stream<Path> paths = Files.walk(srcPath)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(p -> processFile(p, srcPath, files));
        } catch (IOException e) {
            e.printStackTrace();
        }

        // сортируем по длине текста, что даёт быстрый отсев при сравнении
        files.sort(Comparator.comparingInt(f -> f.text.length()));

        Map<String, List<String>> copies = new TreeMap<>();

        int n = files.size();
        for (int i = 0; i < n; i++) {
            FileInfo a = files.get(i);
            for (int j = i + 1; j < n; j++) {
                FileInfo b = files.get(j);

                // тк массив отсортирован по длине, все следующие файлы будут только длиннее
                if (b.text.length() - a.text.length() >= LIMIT) {
                    break;
                }

                // если тексты "похожи" - добавляем друг друга в списки копий
                if (isCopy(a.text, b.text)) {
                    copies.computeIfAbsent(a.path, k -> new ArrayList<>()).add(b.path);
                    copies.computeIfAbsent(b.path, k -> new ArrayList<>()).add(a.path);
                }
            }
        }

        // для каждого файла печатаем его путь, потом отсортированные пути копий
        for (Map.Entry<String, List<String>> e : copies.entrySet()) {
            System.out.println(e.getKey());
            List<String> list = e.getValue();
            Collections.sort(list);
            for (String c : list) {
                System.out.println(c);
            }
            System.out.println();
        }
    }

    // обрабатывает файл
    private static void processFile(Path file, Path srcPath, List<FileInfo> results) {
        String content;
        try {
            content = readFileIgnoringErrors(file);
        } catch (IOException e) {
            return;
        }

        // тестовые файлы не рассматриваем
        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        // чистим
        String s = removePackageAndImports(content);
        s = removeComments(s);
        s = collapseWhitespace(s); // все < 33 подряд -> один пробел
        s = s.trim();              // обрезаем пробелы по краям

        String relPath = srcPath.relativize(file).toString();
        results.add(new FileInfo(relPath, s));
    }

    // читает файл с определением кодировки и заменой битых байтов
    private static String readFileIgnoringErrors(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);

        Charset charset = StandardCharsets.UTF_8;
        int offset = 0;

        // проверяем кодировку в начале файла
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF
                && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            offset = 3; // utf-8 BOM
        } else if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xFE) {
            charset = StandardCharsets.UTF_16LE; // utf-16 little endian
            offset = 2;
        } else if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFE
                && (bytes[1] & 0xFF) == 0xFF) {
            charset = StandardCharsets.UTF_16BE; // utf-16 big endian
            offset = 2;
        }

        CharsetDecoder decoder = charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)     // битые байты заменяем
                .onUnmappableCharacter(CodingErrorAction.REPLACE);

        return decoder.decode(java.nio.ByteBuffer.wrap(bytes, offset, bytes.length - offset))
                .toString();
    }

    // удаляет package и import
    private static String removePackageAndImports(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int i = 0, len = text.length();

        while (i < len) {
            int lineStart = i;
            int lineEnd = i;
            while (lineEnd < len && text.charAt(lineEnd) != '\n'
                    && text.charAt(lineEnd) != '\r') {
                lineEnd++;
            }
            int afterLine = lineEnd;
            if (afterLine < len) {
                if (text.charAt(afterLine) == '\r') afterLine++;
                if (afterLine < len && text.charAt(afterLine) == '\n') afterLine++;
            }

            int p = lineStart;
            while (p < lineEnd && text.charAt(p) <= ' ') p++;

            boolean isPkg = false, isImp = false;
            if (lineEnd - p >= 8 && text.startsWith("package ", p)) isPkg = true;
            else if (lineEnd - p >= 7 && text.startsWith("import ", p)) isImp = true;

            if (!isPkg && !isImp) {
                result.append(text, lineStart, afterLine);
            }
            i = afterLine;
        }
        return result.toString();
    }

    // удаляет комментарии
    private static String removeComments(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            char c = text.charAt(i);

            if (c == '"') {
                // строковый литерал - копируем целиком, внутри комментарии не ищем
                result.append(c); i++;
                while (i < len) {
                    char d = text.charAt(i);
                    result.append(d); i++;
                    if (d == '\\' && i < len) { result.append(text.charAt(i)); i++; }
                    else if (d == '"') break;
                }
            } else if (c == '\'') {
                // символьный литерал - тоже копируем целиком
                result.append(c); i++;
                while (i < len) {
                    char d = text.charAt(i);
                    result.append(d); i++;
                    if (d == '\\' && i < len) { result.append(text.charAt(i)); i++; }
                    else if (d == '\'') break;
                }
            } else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '/') {
                // однострочный комментарий - пропускаем до конца строки
                i += 2;
                while (i < len && text.charAt(i) != '\n' && text.charAt(i) != '\r') i++;
            } else if (c == '/' && i + 1 < len && text.charAt(i + 1) == '*') {
                // многострочный комментарий - пропускаем до */
                i += 2;
                while (i + 1 < len && !(text.charAt(i) == '*' && text.charAt(i + 1) == '/')) i++;
                if (i + 1 < len) i += 2; else i = len;
            } else {
                result.append(c);
                i++;
            }
        }
        return result.toString();
    }

    // все пустые символы с кодом в один пробел
    private static String collapseWhitespace(String text) {
        StringBuilder result = new StringBuilder(text.length());
        int len = text.length();
        boolean prevWasControl = false;
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!prevWasControl) {
                    result.append(' ');
                    prevWasControl = true;
                }
            } else {
                result.append(c);
                prevWasControl = false;
            }
        }
        return result.toString();
    }

    // проверяет, являются ли два текста "копиями"
    private static boolean isCopy(String a, String b) {
        int n = a.length(), m = b.length();
        // если разница в длине уже >= LIMIT - расстояние точно >= LIMIT
        if (Math.abs(n - m) >= LIMIT) return false;

        // для экономии памяти считаем по более короткой строке
        if (n > m) {
            String t = a; a = b; b = t;
            int tmp = n; n = m; m = tmp;
        }

        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];

        for (int j = 0; j <= n; j++) {
            prev[j] = j;
        }

        for (int i = 1; i <= m; i++) {
            curr[0] = i;
            int minInRow = curr[0];
            char cb = b.charAt(i - 1);

            int start = Math.max(1, i - LIMIT + 1);
            int end = Math.min(n, i + LIMIT - 1);


            if (start > 1) curr[start - 1] = LIMIT;

            for (int j = start; j <= end; j++) {
                int cost = (a.charAt(j - 1) == cb) ? 0 : 1;
                // стандартная формула Левенштейна
                int v = Math.min(
                        Math.min(prev[j] + 1, curr[j - 1] + 1),
                        prev[j - 1] + cost
                );
                curr[j] = v;
                if (v < minInRow) minInRow = v;
            }

            if (end < n) curr[end + 1] = LIMIT;

            if (minInRow >= LIMIT) {
                return false;
            }

            int[] t = prev; prev = curr; curr = t;
        }

        return prev[n] < LIMIT;
    }

    private static class FileInfo {
        final String path;
        final String text;

        FileInfo(String path, String text) {
            this.path = path;
            this.text = text;
        }
    }
}