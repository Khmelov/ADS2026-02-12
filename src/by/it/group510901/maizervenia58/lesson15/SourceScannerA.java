package by.it.group510901.maizervenia58.lesson15;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class SourceScannerA {

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<String> result = new ArrayList<>();
        List<Path> files = new ArrayList<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".java")).forEach(files::add);

        for (Path p : files) {
            // new String(..., UTF_8) не бросает MalformedInputException - плохие байты просто заменяются
            String text = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;

            // 1. удаляем package и import (один проход по строкам - O(n))
            StringBuilder sb = new StringBuilder();
            for (String line : text.split("\n")) {
                String t = line.trim();
                if (t.startsWith("package") || t.startsWith("import")) continue;
                sb.append(line).append("\n");
            }

            // 2. удаляем символы с кодом < 33 в начале и в конце
            int l = 0, r = sb.length();
            while (l < r && sb.charAt(l) < 33) l++;
            while (r > l && sb.charAt(r - 1) < 33) r--;
            String res = sb.substring(l, r);

            int size = res.getBytes().length;
            result.add(size + " " + root.relativize(p));
        }

        // сортировка: по размеру, при равенстве - по пути
        result.sort((a, b) -> {
            int sa = Integer.parseInt(a.split(" ")[0]);
            int sb2 = Integer.parseInt(b.split(" ")[0]);
            if (sa != sb2) return sa - sb2;
            return a.substring(a.indexOf(' ') + 1).compareTo(b.substring(b.indexOf(' ') + 1));
        });

        // выводим всё одной строкой - так намного быстрее, чем println в цикле
        StringBuilder out = new StringBuilder();
        for (String s : result) out.append(s).append("\n");
        System.out.print(out);
    }
}
