package by.it.group551001.telipko.lesson15;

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
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    record Result(String path, int size) { }

    private static final Charset FALLBACK = Charset.forName("windows-1251");

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                        .filter(p -> p.toString().endsWith(".java"))
                        .toList();
        }

        List<Result> results = new ArrayList<>();
        for (Path file : files) {
            String text = read(file);
            if (text.contains("@Test") || text.contains("org.junit.Test")) {
                continue;
            }
            text = removePackageAndImports(text);
            text = removeComments(text);
            text = trimLowChars(text);
            text = removeEmptyLines(text);
            int size = text.getBytes(StandardCharsets.UTF_8).length;
            results.add(new Result(root.relativize(file).toString(), size));
        }

        results.sort(Comparator.comparingInt(Result::size)
                               .thenComparing(Result::path));
        for (Result r : results) {
            System.out.println(r.size() + " " + r.path());
        }
    }


    static String read(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            try {
                return FALLBACK.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPLACE)
                        .onUnmappableCharacter(CodingErrorAction.REPLACE)
                        .decode(ByteBuffer.wrap(bytes)).toString();
            } catch (CharacterCodingException ex) {
                return "";
            }
        }
    }

    static String removePackageAndImports(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int start = 0;
        while (start < n) {
            int end = text.indexOf('\n', start);
            int next = (end < 0) ? n : end + 1;
            int i = start;
            while (i < next && (text.charAt(i) == ' ' || text.charAt(i) == '\t')) i++;
            if (!startsWithWord(text, i, next, "package")
                    && !startsWithWord(text, i, next, "import")) {
                sb.append(text, start, next);
            }
            start = next;
        }
        return sb.toString();
    }

    private static boolean startsWithWord(String s, int from, int limit, String word) {
        int after = from + word.length();
        return after < limit
                && s.regionMatches(from, word, 0, word.length())
                && Character.isWhitespace(s.charAt(after));
    }

    static String removeComments(String s) {
        final int CODE = 0, LINE = 1, BLOCK = 2, STR = 3, CHR = 4, TEXT = 5;
        StringBuilder sb = new StringBuilder(s.length());
        int n = s.length();
        int state = CODE;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            char next = (i + 1 < n) ? s.charAt(i + 1) : '\0';
            switch (state) {
                case CODE -> {
                    if (c == '/' && next == '/') { state = LINE; i++; }
                    else if (c == '/' && next == '*') { state = BLOCK; i++; }
                    else if (c == '"' && next == '"' && i + 2 < n && s.charAt(i + 2) == '"') {
                        sb.append("\"\"\""); i += 2; state = TEXT;
                    }
                    else if (c == '"') { sb.append(c); state = STR; }
                    else if (c == '\'') { sb.append(c); state = CHR; }
                    else sb.append(c);
                }
                case LINE -> {
                    if (c == '\n') { sb.append(c); state = CODE; }
                }
                case BLOCK -> {
                    if (c == '*' && next == '/') { state = CODE; i++; }
                }
                case STR, CHR -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) { sb.append(next); i++; }
                    else if ((state == STR && c == '"') || (state == CHR && c == '\'') || c == '\n') {
                        state = CODE;
                    }
                }
                case TEXT -> {
                    sb.append(c);
                    if (c == '\\' && i + 1 < n) { sb.append(next); i++; }
                    else if (c == '"' && next == '"' && i + 2 < n && s.charAt(i + 2) == '"') {
                        sb.append("\"\""); i += 2; state = CODE;
                    }
                }
            }
        }
        return sb.toString();
    }

    static String trimLowChars(String s) {
        int b = 0, e = s.length();
        while (b < e && s.charAt(b) < 33) b++;
        while (e > b && s.charAt(e - 1) < 33) e--;
        return s.substring(b, e);
    }

    static String removeEmptyLines(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int start = 0;
        while (start < n) {
            int end = text.indexOf('\n', start);
            int next = (end < 0) ? n : end + 1;
            boolean empty = true;
            for (int i = start; i < next; i++) {
                if (text.charAt(i) >= 33) { empty = false; break; }
            }
            if (!empty) sb.append(text, start, next);
            start = next;
        }
        return trimLowChars(sb.toString());
    }
}
