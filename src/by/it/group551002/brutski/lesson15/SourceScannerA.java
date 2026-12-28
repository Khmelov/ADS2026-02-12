package by.it.group551002.brutski.lesson15;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerA {
    static class File {
        int size;
        String relPath;

        File(int size, String relativePath) {
            this.size = size;
            this.relPath = relativePath;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir") + java.io.File.separator + "src" + java.io.File.separator;
        Path srcPath = Paths.get(src);

        if (!Files.exists(srcPath)) {
            return;
        }

        List<File> results = new ArrayList<>();

        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.IGNORE)
                .onUnmappableCharacter(CodingErrorAction.IGNORE);

        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk.filter(Files::isRegularFile).filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                try {
                    byte[] bytes = Files.readAllBytes(p);
                    String content = decoder.reset().decode(ByteBuffer.wrap(bytes)).toString();

                    if (content.contains("@Test") || content.contains("org.junit.Test")) {
                        return;
                    }

                    String processed = removePackageAndImports(content);
                    processed = trim33Chars(processed);
                    int byteSize = processed.getBytes(StandardCharsets.UTF_8).length;
                    String relPath = srcPath.relativize(p).toString();

                    results.add(new File(byteSize, relPath));
                }
                catch (IOException ignored) {

                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingInt((File f) -> f.size).thenComparing(f -> f.relPath));

        for (File fd : results) {
            System.out.println(fd.size + " " + fd.relPath);
        }
    }

    private static String removePackageAndImports(String text) {
        StringBuilder res = new StringBuilder(text.length());
        int len;
        int i;
        i = 0;
        len = text.length();

        while (i < len) {
            int start = i;

            int end = text.indexOf('\n', i);
            int nextStart;
            if (end == -1) {
                end = len;
                nextStart = len;
            } else {
                nextStart = end + 1;
            }

            int pos = start;
            while (pos < end && text.charAt(pos) <= ' ') {
                pos++;
            }

            if (!startsWord(text, pos, end, "package") && !startsWord(text, pos, end, "import")) {
                res.append(text, start, nextStart);
            }

            i = nextStart;
        }
        return res.toString();
    }

    private static boolean startsWord(String text, int pos, int end, String word) {
        if (end - pos < word.length()) {
            return false;
        }
        for (int j = 0; j < word.length(); j++) {
            if (text.charAt(pos + j) != word.charAt(j)) {
                return false;
            }
        }

        if (pos + word.length() < end) {
            char nextChar = text.charAt(pos + word.length());
            return nextChar <= ' ' || nextChar == ';';
        }
        return true;
    }


    private static String trim33Chars(String text) {
        int start;
        int end;
        start = 0;
        end = text.length();

        while (start < end && text.charAt(start) < 33) {
            start++;
        }
        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }
        return text.substring(start, end);
    }
}
