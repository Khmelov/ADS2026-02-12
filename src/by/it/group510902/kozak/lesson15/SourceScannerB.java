package by.it.group510902.kozak.lesson15;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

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
                    Charset charset = StandardCharsets.UTF_8;
                    String text;
                    try {
                        text = Files.readString(path, charset);
                    } catch (MalformedInputException e) {
                        // файл не в UTF-8: читаем в однобайтовой кодировке,
                        // она принимает любые байты и не меняет их количество
                        charset = StandardCharsets.ISO_8859_1;
                        text = Files.readString(path, charset);
                    }

                    // тесты пропускаем
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        continue;
                    }

                    // сначала комментарии, чтобы не задеть import внутри них
                    text = removeComments(text);
                    text = removeExtraLines(text);
                    // trim() убирает в начале и конце все символы с кодом < 33
                    text = text.trim();

                    int size = text.getBytes(charset).length;
                    result.add(new FileInfo(root.relativize(path).toString(), size));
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

    // один проход по тексту, поэтому сложность O(n)
    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder();
        int n = text.length();
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            if (text.startsWith("//", i)) {
                // пропускаем всё до конца строки
                while (i < n && text.charAt(i) != '\n') {
                    i++;
                }
            } else if (text.startsWith("/*", i)) {
                // пропускаем всё до закрывающих символов
                int end = text.indexOf("*/", i + 2);
                i = (end == -1) ? n : end + 2;
            } else if (c == '"' || c == '\'') {
                // строки и символы копируем целиком: // внутри них не комментарий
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

    // убираем package, импорты и пустые строки за один проход
    private static String removeExtraLines(String text) {
        StringBuilder sb = new StringBuilder();

        for (String line : text.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()
                    || trimmed.startsWith("package ")
                    || trimmed.startsWith("import ")) {
                continue;
            }
            sb.append(line).append("\n");
        }

        return sb.toString();
    }
}

