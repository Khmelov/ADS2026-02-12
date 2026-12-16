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

public class SourceScannerB {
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

                    String noImports = removePackageAndImports(content);

                    String noComments = removeComments(noImports);

                    String trimmed = trim33Chars(noComments);

                    String cleaned = removeEmptyLines(trimmed);

                    int byteSize = cleaned.getBytes(StandardCharsets.UTF_8).length;

                    String relPath = srcPath.relativize(p).toString();

                    results.add(new File(byteSize, relPath));
                }
                catch (IOException ignored) {

                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort(Comparator.comparingInt((File f) -> f.size)
                .thenComparing(f -> f.relPath));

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

    private static String removeComments(String text) {
        StringBuilder res = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        while (i < len) {
            char c = text.charAt(i);
            char next = (i + 1 < len) ? text.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    res.append(c);
                }
                i++;
            } else if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i += 2;
                } else {
                    i++;
                }
            } else if (inString) {
                res.append(c);
                if (c == '\\' && i + 1 < len) {
                    res.append(next);
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = false;
                    }
                    i++;
                }
            } else if (inChar) {
                res.append(c);
                if (c == '\\' && i + 1 < len) {
                    res.append(next);
                    i += 2;
                } else {
                    if (c == '\'') {
                        inChar = false;
                    }
                    i++;
                }
            } else {
                if (c == '/' && next == '/') {
                    inLineComment = true;
                    i += 2;
                } else if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i += 2;
                } else {
                    if (c == '"') {
                        inString = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                    res.append(c);
                    i++;
                }
            }
        }
        return res.toString();
    }

    private static String removeEmptyLines(String text) {
        StringBuilder res = new StringBuilder(text.length());
        int len = text.length();
        int i = 0;

        while (i < len) {
            int lineStart = i;
            int lineEnd = text.indexOf('\n', i);
            int nextStart = (lineEnd == -1) ? len : lineEnd + 1;
            if (lineEnd == -1) {
                lineEnd = len;
            }

            boolean isEmpty = true;
            for (int pos = lineStart; pos < lineEnd; pos++) {
                if (text.charAt(pos) >= 33) {
                    isEmpty = false;
                    break;
                }
            }

            if (!isEmpty) {
                res.append(text, lineStart, nextStart);
            }

            i = nextStart;
        }
        return res.toString();
    }
}
