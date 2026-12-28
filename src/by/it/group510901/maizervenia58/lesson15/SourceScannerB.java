package by.it.group510901.maizervenia58.lesson15;

import java.io.File;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SourceScannerB {

    // читаем как UTF-8, а если файл в другой кодировке - читаем как windows-1251
    static String read(Path p) throws Exception {
        try {
            return Files.readString(p);
        } catch (MalformedInputException e) {
            return new String(Files.readAllBytes(p), "windows-1251");
        }
    }

    // удаление комментариев за один проход (строки "..." и '...' не трогаем)
    static String removeComments(String s) {
        StringBuilder sb = new StringBuilder();
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n && s.charAt(i + 1) == '/') {          // // комментарий
                while (i < n && s.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && s.charAt(i + 1) == '*') {   // /* комментарий */
                i += 2;
                while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) i++;
                i += 2;
            } else if (c == '"' || c == '\'') {                              // строка или символ
                sb.append(c);
                i++;
                while (i < n && s.charAt(i) != c) {
                    if (s.charAt(i) == '\\') { sb.append(s.charAt(i)); i++; }
                    if (i < n) { sb.append(s.charAt(i)); i++; }
                }
                if (i < n) { sb.append(c); i++; }
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<String> result = new ArrayList<>();
        List<Path> files = new ArrayList<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".java")).forEach(files::add);

        for (Path p : files) {
            String text = read(p);
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;

            // 1. удаляем package и import
            StringBuilder sb = new StringBuilder();
            for (String line : text.split("\n")) {
                String t = line.trim();
                if (t.startsWith("package") || t.startsWith("import")) continue;
                sb.append(line).append("\n");
            }

            // 2. удаляем комментарии
            String s = removeComments(sb.toString());

            // 3. удаляем символы < 33 в начале и в конце
            int l = 0, r = s.length();
            while (l < r && s.charAt(l) < 33) l++;
            while (r > l && s.charAt(r - 1) < 33) r--;
            s = s.substring(l, r);

            // 4. удаляем пустые строки
            StringBuilder res = new StringBuilder();
            for (String line : s.split("\n")) {
                if (line.trim().isEmpty()) continue;
                if (res.length() > 0) res.append("\n");
                res.append(line);
            }

            int size = res.toString().getBytes().length;
            result.add(size + " " + root.relativize(p));
        }

        result.sort((a, b) -> {
            int sa = Integer.parseInt(a.split(" ")[0]);
            int sb2 = Integer.parseInt(b.split(" ")[0]);
            if (sa != sb2) return sa - sb2;
            return a.substring(a.indexOf(' ') + 1).compareTo(b.substring(b.indexOf(' ') + 1));
        });

        // выводим всё одной строкой - так намного быстрее, чем println в цикле
        StringBuilder out = new StringBuilder();
        for (String x : result) out.append(x).append("\n");
        System.out.print(out);
    }
}
