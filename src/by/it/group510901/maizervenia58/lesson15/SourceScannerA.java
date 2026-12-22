package by.it.group510901.maizervenia58.lesson15;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class SourceScannerA {

    public static void main(String[] args) throws IOException {
        Path src = Path.of(System.getProperty("user.dir"), "src");

        List<String> result = Collections.synchronizedList(new ArrayList<>());

        try (var files = Files.walk(src)) {
            files.filter(p -> p.toString().endsWith(".java"))
                    .toList().parallelStream().forEach(p -> {
                        try {
                            String text = Files.readString(p);

                            if (text.contains("@Test") || text.contains("org.junit.Test"))
                                return;

                            StringBuilder sb = new StringBuilder();

                            for (String line : text.split("\n")) {
                                String s = line.trim();

                                if (s.startsWith("package ") || s.startsWith("import "))
                                    continue;

                                sb.append(line).append('\n');
                            }

                            int size = sb.toString().trim().getBytes().length;

                            result.add(size + " " + src.relativize(p));

                        } catch (IOException ignored) {
                        }
                    });
        }

        result.sort(Comparator.comparingInt((String s) ->
                        Integer.parseInt(s.substring(0, s.indexOf(' '))))
                .thenComparing(s -> s));

        StringBuilder out = new StringBuilder();

        for (String s : result)
            out.append(s).append('\n');

        System.out.print(out);
    }
}