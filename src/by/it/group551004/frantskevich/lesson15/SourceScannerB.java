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

// Как A, но дополнительно: удаляем комментарии (за O(n)) и пустые строки.
// Порядок: package/import -> комментарии -> крайние символы < 33 -> пустые строки.
public class SourceScannerB {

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
            text = removePackageAndImports(text);
            text = removeComments(text);
            text = trimLow(text);
            text = removeEmptyLines(text);
            int size = text.getBytes(StandardCharsets.UTF_8).length;
            result.add(new Entry(size, root.relativize(file).toString()));
        }

        result.sort((a, b) -> a.size != b.size ? Integer.compare(a.size, b.size) : a.path.compareTo(b.path));
        for (Entry e : result) {
            System.out.println(e.size + " " + e.path);
        }
    }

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

    static boolean isTest(String text) {
        return text.contains("@" + "Test") || text.contains("org.junit." + "Test");
    }

    static String removePackageAndImports(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;
        while (lineStart < n) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = lineEnd < 0 ? n : lineEnd + 1;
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

    private enum State { CODE, LINE_COMMENT, BLOCK_COMMENT, STRING, CHAR, TEXT_BLOCK }

    // Конечный автомат, один проход O(n). Комментарии внутри строк/символов/текстовых блоков не трогаем.
    static String removeComments(String text) {
        StringBuilder out = new StringBuilder(text.length());
        State state = State.CODE;
        int n = text.length();
        int i = 0;
        while (i < n) {
            char c = text.charAt(i);
            char d = i + 1 < n ? text.charAt(i + 1) : '\0';
            switch (state) {
                case CODE:
                    if (c == '/' && d == '/') {
                        state = State.LINE_COMMENT;
                        i += 2;
                    } else if (c == '/' && d == '*') {
                        state = State.BLOCK_COMMENT;
                        i += 2;
                    } else if (c == '"' && text.startsWith("\"\"\"", i)) {
                        state = State.TEXT_BLOCK;
                        out.append("\"\"\"");
                        i += 3;
                    } else if (c == '"') {
                        state = State.STRING;
                        out.append(c);
                        i++;
                    } else if (c == '\'') {
                        state = State.CHAR;
                        out.append(c);
                        i++;
                    } else {
                        out.append(c);
                        i++;
                    }
                    break;
                case LINE_COMMENT:
                    if (c == '\n') {      // перевод строки остаётся
                        state = State.CODE;
                        out.append(c);
                    }
                    i++;
                    break;
                case BLOCK_COMMENT:
                    if (c == '*' && d == '/') {
                        state = State.CODE;
                        i += 2;
                    } else {
                        if (c == '\n') {  // сохраняем переводы строк, лишние уберёт удаление пустых строк
                            out.append(c);
                        }
                        i++;
                    }
                    break;
                case STRING:
                case CHAR:
                    out.append(c);
                    if (c == '\\' && i + 1 < n) {
                        out.append(d);
                        i += 2;
                    } else {
                        if ((state == State.STRING && c == '"') || (state == State.CHAR && c == '\'')
                                || c == '\n') {
                            state = State.CODE;
                        }
                        i++;
                    }
                    break;
                case TEXT_BLOCK:
                    if (c == '\\' && i + 1 < n) {
                        out.append(c).append(d);
                        i += 2;
                    } else if (text.startsWith("\"\"\"", i)) {
                        out.append("\"\"\"");
                        state = State.CODE;
                        i += 3;
                    } else {
                        out.append(c);
                        i++;
                    }
                    break;
            }
        }
        return out.toString();
    }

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

    // Пустая строка - строка без символов с кодом >= 33. Один проход O(n).
    static String removeEmptyLines(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int n = text.length();
        int lineStart = 0;
        while (lineStart < n) {
            int lineEnd = text.indexOf('\n', lineStart);
            int next = lineEnd < 0 ? n : lineEnd + 1;
            boolean empty = true;
            for (int i = lineStart; i < next; i++) {
                if (text.charAt(i) >= 33) {
                    empty = false;
                    break;
                }
            }
            if (!empty) {
                out.append(text, lineStart, next);
            }
            lineStart = next;
        }
        return out.toString();
    }
}
