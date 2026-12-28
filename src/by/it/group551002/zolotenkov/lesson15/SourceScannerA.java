package by.it.group551002.zolotenkov.lesson15;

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


    private static final String TEST_ANNOTATION = "@" + "Test";
    private static final String JUNIT_TEST = "org.junit." + "Test";

    private static class Item {
        final long size;
        final String path;

        Item(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        if (Files.isDirectory(root)) {
            try (Stream<Path> walk = Files.walk(root)) {
                walk.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                        .forEach(files::add);
            }
        }

        List<Item> items = new ArrayList<>();
        for (Path file : files) {
            String text = readIgnoringErrors(file);
            if (text.contains(TEST_ANNOTATION) || text.contains(JUNIT_TEST)) continue;

            text = trimControl(removePackageAndImports(text));
            long bytes = text.getBytes(StandardCharsets.UTF_8).length;
            items.add(new Item(bytes, root.relativize(file).toString()));
        }

        items.sort((a, b) -> {
            int c = Long.compare(a.size, b.size);
            return c != 0 ? c : a.path.compareTo(b.path);
        });

        StringBuilder out = new StringBuilder();
        for (Item item : items) {
            out.append(item.size).append(' ').append(item.path).append('\n');
        }
        System.out.print(out);
    }

    // Чтение с игнорированием некорректных байтов: исключение MalformedInputException не возникает.
    private static String readIgnoringErrors(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, StandardCharsets.ISO_8859_1);
        }
    }

    private static String removePackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            int nl = text.indexOf('\n', i);
            int end = (nl < 0) ? n : nl + 1;
            int s = i;
            while (s < end && text.charAt(s) < 33) s++;
            if (!startsWithWord(text, s, end, "package") && !startsWithWord(text, s, end, "import")) {
                sb.append(text, i, end);
            }
            i = end;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String text, int s, int end, String word) {
        int after = s + word.length();
        return after < end && text.startsWith(word, s) && text.charAt(after) < 33;
    }

    private static String trimControl(String text) {
        int from = 0;
        int to = text.length();
        while (from < to && text.charAt(from) < 33) from++;
        while (to > from && text.charAt(to - 1) < 33) to--;
        return text.substring(from, to);
    }
}