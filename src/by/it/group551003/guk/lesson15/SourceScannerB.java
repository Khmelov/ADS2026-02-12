package by.it.group551003.guk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SourceScannerB {

    // Маркеры собраны из частей, чтобы этот файл сам не считался тестом
    private static final String MARK_1 = "@" + "Test";
    private static final String MARK_2 = "org.junit." + "Test";

    private static class Item {
        final String path;
        final int size;

        Item(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);
        if (!Files.isDirectory(root)) {
            System.err.println("Каталог не найден: " + root);
            return;
        }

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<Item> items = new ArrayList<Item>();
        for (Path file : files) {
            String text;
            try {
                text = read(file);
            } catch (IOException e) {
                continue; // нечитаемый файл пропускаем
            }
            if (text.contains(MARK_1) || text.contains(MARK_2)) {
                continue; // тесты не обрабатываем
            }
            text = stripComments(text);          // O(n)
            text = stripLines(text);             // O(n): package, import, пустые строки
            text = trimLow(text);                // символы < 33 по краям
            int size = text.getBytes(StandardCharsets.UTF_8).length;
            items.add(new Item(root.relativize(file).toString(), size));
        }

        Collections.sort(items, new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                if (a.size != b.size) {
                    return Integer.compare(a.size, b.size);
                }
                return a.path.compareTo(b.path);
            }
        });

        for (Item it : items) {
            System.out.println(it.size + " " + it.path);
        }
    }

    /**
     * Корректная обработка MalformedInputException: строгое декодирование
     * (REPORT) сначала в UTF-8, затем в windows-1251, и в крайнем случае
     * в ISO-8859-1, который декодирует любые байты без ошибок.
     */
    private static String read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        List<Charset> candidates = new ArrayList<Charset>();
        candidates.add(StandardCharsets.UTF_8);
        if (Charset.isSupported("windows-1251")) {
            candidates.add(Charset.forName("windows-1251"));
        }
        for (Charset cs : candidates) {
            try {
                return cs.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
            } catch (CharacterCodingException e) {
                // пробуем следующую кодировку
            }
        }
        return new String(bytes, StandardCharsets.ISO_8859_1);
    }

    /**
     * Удаление комментариев одним проходом, O(n).
     * Учитывает строковые литералы, символьные литералы и текстовые блоки,
     * чтобы не принять "//" внутри строки за комментарий.
     */
    private static String stripComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            char d = (i + 1 < n) ? s.charAt(i + 1) : 0;

            if (c == '/' && d == '/') {
                i += 2;
                while (i < n && s.charAt(i) != '\n') i++; // '\n' оставляем
            } else if (c == '/' && d == '*') {
                i += 2;
                while (i < n && !(s.charAt(i) == '*' && i + 1 < n && s.charAt(i + 1) == '/')) i++;
                i = Math.min(n, i + 2);
            } else if (c == '"') {
                if (i + 2 < n && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                    // текстовый блок
                    sb.append("\"\"\"");
                    i += 3;
                    while (i < n) {
                        char x = s.charAt(i);
                        if (x == '\\' && i + 1 < n) {
                            sb.append(x).append(s.charAt(i + 1));
                            i += 2;
                        } else if (x == '"' && i + 2 < n
                                && s.charAt(i + 1) == '"' && s.charAt(i + 2) == '"') {
                            sb.append("\"\"\"");
                            i += 3;
                            break;
                        } else {
                            sb.append(x);
                            i++;
                        }
                    }
                } else {
                    i = copyLiteral(s, i, '"', sb);
                }
            } else if (c == '\'') {
                i = copyLiteral(s, i, '\'', sb);
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    /** Копирует строковый или символьный литерал, начиная с кавычки; возвращает новую позицию. */
    private static int copyLiteral(String s, int i, char quote, StringBuilder sb) {
        int n = s.length();
        sb.append(quote);
        i++;
        while (i < n) {
            char x = s.charAt(i);
            if (x == '\\' && i + 1 < n) {
                sb.append(x).append(s.charAt(i + 1));
                i += 2;
            } else if (x == quote) {
                sb.append(x);
                return i + 1;
            } else if (x == '\n') {
                return i; // незакрытый литерал, не выходим за строку
            } else {
                sb.append(x);
                i++;
            }
        }
        return i;
    }

    /** Один проход по строкам, O(n): убирает package, import и пустые строки. */
    private static String stripLines(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int nl = text.indexOf('\n', pos);
            int end = (nl < 0) ? n : nl + 1;
            if (!isBlank(text, pos, end)
                    && !startsWithKeyword(text, pos, end, "package")
                    && !startsWithKeyword(text, pos, end, "import")) {
                sb.append(text, pos, end);
            }
            pos = end;
        }
        return sb.toString();
    }

    private static boolean isBlank(String s, int from, int to) {
        for (int i = from; i < to; i++) {
            if (s.charAt(i) >= 33) return false;
        }
        return true;
    }

    private static boolean startsWithKeyword(String s, int from, int to, String kw) {
        int i = from;
        while (i < to && s.charAt(i) < 33) i++;
        int kl = kw.length();
        if (i + kl >= to) return false;
        if (!s.startsWith(kw, i)) return false;
        return Character.isWhitespace(s.charAt(i + kl));
    }

    /** Удаляет символы с кодом < 33 в начале и в конце. */
    private static String trimLow(String s) {
        int b = 0, e = s.length();
        while (b < e && s.charAt(b) < 33) b++;
        while (e > b && s.charAt(e - 1) < 33) e--;
        return s.substring(b, e);
    }
}