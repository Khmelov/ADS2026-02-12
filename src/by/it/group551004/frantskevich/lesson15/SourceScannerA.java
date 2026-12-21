package by.it.group551004.frantskevich.lesson15;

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
import java.util.List;
import java.util.stream.Stream;

// Размеры (в байтах) всех не-тестовых *.java из src после удаления package/import
// и крайних символов с кодом < 33. Вывод: "размер путь", сортировка по размеру, затем по пути.
public class SourceScannerA {

    private static class Entry {
        final int size;
        final String path;

        Entry(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir") + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
        }

        List<Entry> result = new ArrayList<>();
        for (Path file : files) {
            String text = readIgnoringErrors(file);
            if (text == null || isTest(text)) {
                continue;
            }
            text = trimLow(removePackageAndImports(text));
            int size = text.getBytes(StandardCharsets.UTF_8).length;
            result.add(new Entry(size, root.relativize(file).toString()));
        }

        result.sort((a, b) -> a.size != b.size ? Integer.compare(a.size, b.size) : a.path.compareTo(b.path));
        for (Entry e : result) {
            System.out.println(e.size + " " + e.path);
        }
    }

    // MalformedInputException обходим: битые байты заменяются символом-заменителем, а не бросают исключение
    static String readIgnoringErrors(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPLACE)
                    .onUnmappableCharacter(CodingErrorAction.REPLACE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    // "@" + "Test": чтобы сам этот файл не считал себя тестом
    static boolean isTest(String text) {
        return text.contains("@" + "Test") || text.contains("org.junit." + "Test");
    }

    // Один проход O(n): идём по строкам, строки package/import не копируем в результат.
    static String removePackageAndImports(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;
        while (lineStart < n) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = lineEnd < 0 ? n : lineEnd + 1;  // next - начало следующей строки
            int i = lineStart;
            while (i < next && text.charAt(i) < 33 && text.charAt(i) != '\n') {
                i++;
            }
            if (!startsWithWord(text, i, next, "package") && !startsWithWord(text, i, next, "import")) {
                out.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return out.toString();
    }

    private static boolean startsWithWord(String text, int from, int to, String word) {
        int end = from + word.length();
        return end < to && text.startsWith(word, from) && text.charAt(end) < 33;
    }

    // Удаление всех символов с кодом < 33 в начале и в конце текста
    static String trimLow(String text) {
        int a = 0;
        int b = text.length();
        while (a < b && text.charAt(a) < 33) {
            a++;
        }
        while (b > a && text.charAt(b - 1) < 33) {
            b--;
        }
        return text.substring(a, b);
    }
}
