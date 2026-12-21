package by.it.group510901.hammoudi.lesson15;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class SourceScannerB {

    private record Source(String path, int size) {
    }

    public static void main(String[] args) {
        Path root = Path.of(System.getProperty("user.dir") + File.separator + "src" + File.separator);
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(p -> p.toString().endsWith(".java") && Files.isRegularFile(p)).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        List<Source> sources = files.parallelStream()
                .map(p -> load(root, p))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(Source::size).thenComparing(Source::path))
                .toList();

        StringBuilder out = new StringBuilder();
        for (Source s : sources) {
            out.append(s.size()).append(' ').append(s.path()).append('\n');
        }
        System.out.print(out);
    }

    private static Source load(Path root, Path file) {
        String text = read(file);
        if (text == null || text.contains("@Test") || text.contains("org.junit.Test")) {
            return null;
        }
        String result = removeBlankLines(trimLow(removeHeader(removeComments(text))));
        return new Source(root.relativize(file).toString(), result.getBytes(StandardCharsets.UTF_8).length);
    }

    // MalformedInputException: если файл не в UTF-8, читаем его как windows-1251
    private static String read(Path file) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            try {
                return StandardCharsets.UTF_8.newDecoder()
                        .decode(ByteBuffer.wrap(bytes))
                        .toString();
            } catch (CharacterCodingException e) {
                return new String(bytes, Charset.forName("windows-1251"));
            }
        } catch (IOException e) {
            System.err.println("Cannot read " + file + ": " + e.getMessage());
            return null;
        }
    }

    // удаляет комментарии за O(n), не трогая строки, символы и текстовые блоки
    private static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (s.startsWith("//", i)) {
                while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') i++;
            } else if (s.startsWith("/*", i)) {
                int close = s.indexOf("*/", i + 2);
                i = close < 0 ? n : close + 2;
            } else if (c == '"' || c == '\'') {
                String quote = s.startsWith("\"\"\"", i) ? "\"\"\"" : String.valueOf(c);
                int j = i + quote.length();
                while (j < n && !s.startsWith(quote, j)) {
                    j += s.charAt(j) == '\\' ? 2 : 1;
                }
                j = Math.min(n, j + quote.length());
                sb.append(s, i, j);
                i = j;
            } else {
                sb.append(c);
                i++;
            }
        }
        return sb.toString();
    }

    // удаляет package и import за O(n)
    private static String removeHeader(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int start = 0;
        while (start < text.length()) {
            int newline = text.indexOf('\n', start);
            int end = newline < 0 ? text.length() : newline + 1;
            int pos = start;
            while (true) {
                int p = pos;
                while (p < end && text.charAt(p) < 33) p++;
                if (p >= end || (!text.startsWith("package ", p) && !text.startsWith("import ", p))) break;
                int semicolon = p;
                while (semicolon < end && text.charAt(semicolon) != ';') semicolon++;
                pos = semicolon < end ? semicolon + 1 : end;
            }
            // если после import в строке остался только перевод строки, строка удаляется целиком
            boolean removed = pos > start;
            int rest = pos;
            while (rest < end && text.charAt(rest) < 33) rest++;
            if (!removed || rest < end) sb.append(text, pos, end);
            start = end;
        }
        return sb.toString();
    }

    private static String trimLow(String s) {
        int from = 0;
        int to = s.length();
        while (from < to && s.charAt(from) < 33) from++;
        while (to > from && s.charAt(to - 1) < 33) to--;
        return s.substring(from, to);
    }

    private static String removeBlankLines(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        int start = 0;
        while (start < s.length()) {
            int newline = s.indexOf('\n', start);
            int end = newline < 0 ? s.length() : newline + 1;
            int p = start;
            while (p < end && s.charAt(p) < 33) p++;
            if (p < end) sb.append(s, start, end);
            start = end;
        }
        return sb.toString();
    }
}
