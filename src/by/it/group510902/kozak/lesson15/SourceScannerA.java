package by.it.group510902.kozak.lesson15;
import java.io.File;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    // информация об одном файле
    private static class FileInfo {
        String path;
        int size;

        FileInfo(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);
        List<FileInfo> result = new ArrayList<>();

        // обходим каталог src вместе с подкаталогами
        try (Stream<Path> stream = Files.walk(root)) {
            List<Path> paths = stream.toList();

            for (Path path : paths) {
                if (!Files.isRegularFile(path) || !path.toString().endsWith(".java")) {
                    continue;
                }

                try {
                    String text = Files.readString(path);

                    // тесты пропускаем
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        continue;
                    }

                    text = removePackageAndImports(text);
                    // trim() убирает в начале и конце все символы с кодом < 33
                    text = text.trim();

                    int size = text.getBytes(StandardCharsets.UTF_8).length;
                    result.add(new FileInfo(root.relativize(path).toString(), size));
                } catch (MalformedInputException e) {
                    // файл не в кодировке UTF-8, игнорируем его
                } catch (IOException e) {
                    System.out.println("Не удалось прочитать файл: " + path);
                }
            }
        } catch (IOException e) {
            System.out.println("Не удалось открыть каталог: " + src);
        }

        // сортируем по размеру, при равном размере - по пути
        result.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        for (FileInfo info : result) {
            System.out.println(info.size + " " + info.path);
        }
    }

    // один проход по строкам, поэтому сложность O(n)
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
}

