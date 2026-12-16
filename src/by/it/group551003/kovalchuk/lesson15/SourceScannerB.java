package by.it.group551003.kovalchuk.lesson15;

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
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Objects;

public class SourceScannerB {

    private static final class Item {
        final String path;
        final int size;

        Item(String path, int size) {
            this.path = path;
            this.size = size;
        }
    }

    private static final class Decoded {
        final String text;
        final Charset charset;

        Decoded(String text, Charset charset) {
            this.text = text;
            this.charset = charset;
        }
    }

    static int utf8Length(String s) {
        int n = s.length(), len = 0;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 0x80) len++;
            else if (c < 0x800) len += 2;
            else if (Character.isHighSurrogate(c) && i + 1 < n && Character.isLowSurrogate(s.charAt(i + 1))) { len += 4; i++; }
            else if (Character.isSurrogate(c)) len++;
            else len += 3;
        }
        return len;
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);
        if (!Files.isDirectory(root)) {
            return;
        }

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        List<Item> items = files.parallelStream()
                .map(file -> {
                    try {
                        Decoded d = decode(Files.readAllBytes(file));
                        String text = d.text;
                        if (text.contains("@Test") || text.contains("org.junit.Test")) {
                            return null;
                        }
                        text = removeComments(text);
                        text = removePackageAndImports(text);
                        text = removeBlankLines(text);
                        text = trimControl(text);
                        int size = d.charset == StandardCharsets.UTF_8 ? utf8Length(text) : text.length();
                        return new Item(root.relativize(file).toString(), size);
                    } catch (IOException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));

        items.sort((a, b) -> a.size != b.size
                ? Integer.compare(a.size, b.size)
                : a.path.compareTo(b.path));

        StringBuilder out = new StringBuilder();
        for (Item it : items) {
            out.append(it.size).append(' ').append(it.path).append('\n');
        }
        System.out.print(out);
    }

    private static Decoded decode(byte[] bytes) {
        try {
            String s = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
            return new Decoded(s, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            return new Decoded(new String(bytes, StandardCharsets.ISO_8859_1),
                    StandardCharsets.ISO_8859_1);
        }
    }

    static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n) {
                char d = s.charAt(i + 1);
                if (d == '/') {
                    i += 2;
                    while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') {
                        i++;
                    }
                    continue;
                }
                if (d == '*') {
                    int e = s.indexOf("*/", i + 2);
                    i = e < 0 ? n : e + 2;
                    continue;
                }
            }
            if (c == '"' && s.startsWith("\"\"\"", i)) {
                int j = i + 3;
                while (j < n) {
                    char x = s.charAt(j);
                    if (x == '\\') {
                        j += 2;
                    } else if (x == '"' && s.startsWith("\"\"\"", j)) {
                        j += 3;
                        break;
                    } else {
                        j++;
                    }
                }
                j = Math.min(j, n);
                sb.append(s, i, j);
                i = j;
                continue;
            }
            if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < n) {
                    char x = s.charAt(j);
                    if (x == '\\') {
                        j += 2;
                    } else if (x == c) {
                        j++;
                        break;
                    } else if (x == '\n' || x == '\r') {
                        break;
                    } else {
                        j++;
                    }
                }
                j = Math.min(j, n);
                sb.append(s, i, j);
                i = j;
                continue;
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /** Удаляет package и все import за один проход, O(n). */
    static String removePackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int nl = text.indexOf('\n', pos);
            int end = nl < 0 ? n : nl + 1;

            int q = pos;
            while (q < end && text.charAt(q) < 33) {
                q++;
            }

            int kwLen = 0;
            if (q < end) {
                if (isKeyword(text, q, "package")) {
                    kwLen = 7;
                } else if (isKeyword(text, q, "import")) {
                    kwLen = 6;
                }
            }

            if (kwLen == 0) {
                sb.append(text, pos, end);
                pos = end;
                continue;
            }

            int semi = text.indexOf(';', q + kwLen);
            if (semi < 0) {
                break;
            }
            int after = semi + 1;
            int lineEnd = text.indexOf('\n', after);
            lineEnd = lineEnd < 0 ? n : lineEnd + 1;

            boolean restBlank = true;
            for (int i = after; i < lineEnd; i++) {
                if (text.charAt(i) >= 33) {
                    restBlank = false;
                    break;
                }
            }
            pos = restBlank ? lineEnd : after;
        }
        return sb.toString();
    }

    private static boolean isKeyword(String s, int at, String kw) {
        int e = at + kw.length();
        return e < s.length() && s.startsWith(kw, at) && s.charAt(e) < 33;
    }

    /** Удаляет строки, состоящие только из символов с кодом < 33. */
    static String removeBlankLines(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int nl = s.indexOf('\n', pos);
            int end = nl < 0 ? n : nl + 1;
            boolean blank = true;
            for (int i = pos; i < end; i++) {
                if (s.charAt(i) >= 33) {
                    blank = false;
                    break;
                }
            }
            if (!blank) {
                sb.append(s, pos, end);
            }
            pos = end;
        }
        return sb.toString();
    }

    /** Удаляет символы с кодом < 33 в начале и конце. */
    static String trimControl(String s) {
        int st = 0;
        int en = s.length();
        while (st < en && s.charAt(st) < 33) {
            st++;
        }
        while (en > st && s.charAt(en - 1) < 33) {
            en--;
        }
        return s.substring(st, en);
    }
}

