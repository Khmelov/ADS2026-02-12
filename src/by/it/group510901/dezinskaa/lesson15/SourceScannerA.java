package by.it.group510901.dezinskaa.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerA {

    public static void main(String[] args) throws Exception {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath)) return;


        List<Path> javaFiles; // параллел обход и фильтрац
        try (Stream<Path> stream = Files.walk(srcPath)) {
            javaFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> !p.toString().contains(File.separator + "out" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + "build" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + "target" + File.separator))
                    .filter(p -> !p.toString().contains(File.separator + ".git" + File.separator))
                    .collect(Collectors.toList());
        }


        List<Result> results = javaFiles.parallelStream() // паралл обработк файлов
                .map(p -> processFile(p, srcPath))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());


        results.sort((a, b) -> { // сортир
            int cmp = Long.compare(a.size, b.size);
            if (cmp != 0) return cmp;
            return a.path.compareTo(b.path);
        });


        for (Result r : results) { // вывод
            System.out.println(r.size + " " + r.path);
        }
    }

    static class Result {
        long size;
        String path;
        Result(long size, String path) { this.size = size; this.path = path; }
    }

    private static Result processFile(Path p, Path srcPath) {
        try {
            // быстрое чтение
            byte[] bytes = Files.readAllBytes(p);
            String text = new String(bytes, StandardCharsets.UTF_8);

            // пропускаем тесты
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }

            // удаляем package и импорты
            text = removePackageAndImports(text);
            // обрезаем <33
            text = trimWhitespace(text);

            byte[] outBytes = text.getBytes(StandardCharsets.UTF_8);
            String rel = srcPath.relativize(p).toString();

            return new Result(outBytes.length, rel);
        } catch (Exception e) {
            return null; // пропускаем битые файлы
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder();
        int i = 0, n = text.length();
        while (i < n) {
            int lineStart = i;
            boolean atStart = (lineStart == 0) || text.charAt(lineStart - 1) == '\n';
            if (atStart) {
                int lineEnd = text.indexOf('\n', lineStart);
                if (lineEnd == -1) lineEnd = n;
                String line = text.substring(lineStart, lineEnd).strip();
                if (line.startsWith("package ") || line.startsWith("import ")) {
                    i = (lineEnd < n) ? lineEnd + 1 : n;
                    continue;
                }
            }
            sb.append(text.charAt(i));
            i++;
        }
        return sb.toString();
    }

    private static String trimWhitespace(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }
}