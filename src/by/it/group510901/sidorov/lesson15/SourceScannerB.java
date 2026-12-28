package by.it.group510901.sidorov.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class SourceScannerB {

    private record Item(String path, int size) {
    }

    private static final Charset CP1251 = Charset.forName("windows-1251");

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<Path> files = new ArrayList<>();
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
                    if (attrs.isRegularFile() && file.toString().endsWith(".java")) {
                        files.add(file);
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult visitFileFailed(Path file, IOException exc) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        List<Item> items = new ArrayList<>(
                files.parallelStream()
                        .map(p -> process(root, p))
                        .filter(Objects::nonNull)
                        .toList());

        items.sort(Comparator.comparingInt(Item::size)
                .thenComparing(Item::path));

        StringBuilder out = new StringBuilder(items.size() * 64);
        for (Item item : items) {
            out.append(item.size()).append(' ').append(item.path()).append('\n');
        }
        System.out.print(out);
    }

    private static Item process(Path root, Path p) {
        try {
            String text = decode(Files.readAllBytes(p));
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                return null;
            }
            String cleaned = clean(stripComments(text));
            return new Item(root.relativize(p).toString(), utf8Length(cleaned));
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    // Корректная обработка MalformedInputException: сначала строгое декодирование UTF-8;
    // если файл не в UTF-8, он читается как windows-1251 (эта кодировка не бросает ошибок)
    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, CP1251);
        }
    }


    // Удаление комментариев за один проход O(n).
    // Строковые и символьные литералы и текстовые блоки копируются как есть,
    // чтобы "//" или "/*" внутри них не считались комментарием
    private static String stripComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);

            if (c == '/' && i + 1 < n) {
                char d = s.charAt(i + 1);
                if (d == '/') { // Однострочный
                    i += 2;
                    while (i < n && s.charAt(i) != '\n') {
                        i++;
                    }
                    continue; // '\n' останется в тексте
                }
                if (d == '*') { // Блочный
                    i += 2;
                    while (i + 1 < n && !(s.charAt(i) == '*' && s.charAt(i + 1) == '/')) {
                        i++;
                    }
                    i += 2;
                    continue;
                }
            }

            if (c == '"') {
                if (s.startsWith("\"\"\"", i)) { // Текстовый блок
                    sb.append("\"\"\"");
                    i += 3;
                    while (i < n) {
                        if (s.startsWith("\"\"\"", i)) {
                            sb.append("\"\"\"");
                            i += 3;
                            break;
                        }
                        char ch = s.charAt(i);
                        if (ch == '\\' && i + 1 < n) {
                            sb.append(ch).append(s.charAt(i + 1));
                            i += 2;
                        } else {
                            sb.append(ch);
                            i++;
                        }
                    }
                } else { // Обычная строка
                    i = copyLiteral(s, i, '"', sb);
                }
                continue;
            }

            if (c == '\'') {
                i = copyLiteral(s, i, '\'', sb);
                continue;
            }

            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    // Копирует литерал, начинающийся в позиции i, и возвращает позицию после него.
    private static int copyLiteral(String s, int i, char quote, StringBuilder sb) {
        int n = s.length();
        sb.append(quote);
        i++;
        while (i < n) {
            char ch = s.charAt(i);
            sb.append(ch);
            i++;
            if (ch == '\\' && i < n) {
                sb.append(s.charAt(i));
                i++;
            } else if (ch == quote || ch == '\n') {
                break;
            }
        }
        return i;
    }

    // Один проход O(n) по строкам: убирает строки package/import и пустые строки,
    // затем обрезает символы с кодом < 33 в начале и конце.
    private static String clean(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);

        int pos = 0;
        while (pos < n) {
            int end = text.indexOf('\n', pos);
            int next = (end == -1) ? n : end + 1;

            int i = pos;
            while (i < next && text.charAt(i) <= ' ') {
                i++;
            }
            boolean blank = (i == next);
            boolean skip = blank
                    || startsWithWord(text, i, next, "package")
                    || startsWithWord(text, i, next, "import");
            if (!skip) {
                sb.append(text, pos, next);
            }
            pos = next;
        }

        int start = 0;
        int finish = sb.length();
        while (start < finish && sb.charAt(start) < 33) {
            start++;
        }
        while (finish > start && sb.charAt(finish - 1) < 33) {
            finish--;
        }
        return sb.substring(start, finish);
    }

    private static boolean startsWithWord(String s, int from, int limit, String word) {
        int len = word.length();
        if (from + len >= limit || !s.startsWith(word, from)) {
            return false;
        }
        char c = s.charAt(from + len);
        return c <= ' ' || c == ';';
    }

    private static int utf8Length(String s) {
        int size = 0;
        int n = s.length();
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) {
                size += 1;
            } else if (c < 0x800) {
                size += 2;
            } else if (Character.isHighSurrogate(c) && i + 1 < n
                    && Character.isLowSurrogate(s.charAt(i + 1))) {
                size += 4;
                i++;
            } else {
                size += 3;
            }
        }
        return size;
    }
}