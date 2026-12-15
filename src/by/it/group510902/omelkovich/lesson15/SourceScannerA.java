package by.it.group510902.omelkovich.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {

    private static class Item {
        final int size;
        final String path;

        Item(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    private static String readIgnoringErrors(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;
        while (i < n) {
            int end = text.indexOf('\n', i);
            end = (end == -1) ? n : end + 1;          // конец строки вместе с переводом строки

            int p = i;
            while (p < end && text.charAt(p) <= ' ') p++;   // пропускаем отступ
            boolean skip = text.startsWith("package ", p) || text.startsWith("import ", p);
            if (!skip) sb.append(text, i, end);
            i = end;
        }
        return sb.toString();
    }

    // удаляет символы с кодом < 33 в начале и конце
    private static String trimLow(String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) < 33) start++;
        while (end > start && text.charAt(end - 1) < 33) end--;
        return text.substring(start, end);
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .forEach(files::add);
        }

        List<Item> items = new ArrayList<>();
        for (Path file : files) {
            String text;
            try {
                text = readIgnoringErrors(file);
            } catch (IOException e) {
                continue;                              // нечитаемый файл скип
            }
            if (text.contains("@Test") || text.contains("org.junit.Test")) continue;

            text = trimLow(removePackageAndImports(text));
            int size = text.getBytes(StandardCharsets.UTF_8).length;
            String relative = root.relativize(file).toString();
            items.add(new Item(size, relative));
        }

        items.sort((a, b) -> {
            if (a.size != b.size) return Integer.compare(a.size, b.size);
            return a.path.compareTo(b.path);
        });

        StringBuilder out = new StringBuilder();
        for (Item item : items) {
            out.append(item.size).append(' ').append(item.path).append('\n');
        }
        System.out.print(out);
    }
}
