package by.it.group510901.halavachou.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerB {

    static class FileInfo {
        int size;
        String path;

        FileInfo(int size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Path.of(src);

        List<FileInfo> results = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(root)) {
            walk.forEach(p -> {
                if (Files.isRegularFile(p) && p.toString().endsWith(".java")) {
                    String text = readFile(p);
                    if (text == null) {
                        return;
                    }
                    if (text.contains("@Test") || text.contains("org.junit.Test")) {
                        return;
                    }
                    String cleaned = cleanText(text);
                    int size = cleaned.getBytes(StandardCharsets.UTF_8).length;
                    String relPath = root.relativize(p).toString();
                    results.add(new FileInfo(size, relPath));
                }
            });
        } catch (IOException e) {
            e.printStackTrace();
        }

        results.sort((a, b) -> {
            if (a.size != b.size) {
                return Integer.compare(a.size, b.size);
            }
            return a.path.compareTo(b.path);
        });

        StringBuilder out = new StringBuilder();
        for (FileInfo info : results) {
            out.append(info.size).append(" ").append(info.path).append("\n");
        }
        System.out.print(out);
    }

    private static String readFile(Path p) {
        try {
            byte[] bytes = Files.readAllBytes(p);
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.IGNORE)
                    .onUnmappableCharacter(CodingErrorAction.IGNORE);
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static String cleanText(String text) {
        String noComments = removeComments(text);
        StringBuilder sb = new StringBuilder(noComments.length());
        int n = noComments.length();
        int i = 0;

        while (i < n) {
            int lineStart = i;
            while (i < n && noComments.charAt(i) != '\n') {
                i++;
            }
            int lineEnd = i;
            if (i < n && noComments.charAt(i) == '\n') {
                i++;
            }

            int j = lineStart;
            while (j < lineEnd && noComments.charAt(j) < 33) {
                j++;
            }

            if (j == lineEnd) {
                continue;
            }

            boolean isPackage = noComments.startsWith("package ", j) || noComments.startsWith("package\t", j);
            boolean isImport = noComments.startsWith("import ", j) || noComments.startsWith("import\t", j);

            if (!isPackage && !isImport) {
                sb.append(noComments, lineStart, i);
            }
        }

        int start = 0;
        int end = sb.length();
        while (start < end && sb.charAt(start) < 33) {
            start++;
        }
        while (end > start && sb.charAt(end - 1) < 33) {
            end--;
        }
        return sb.substring(start, end);
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        boolean inString = false;
        boolean inChar = false;
        boolean inLineComment = false;
        boolean inBlockComment = false;

        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                    sb.append(c);
                }
            } else if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
            } else if (inString) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
            } else if (inChar) {
                sb.append(c);
                if (c == '\\' && i + 1 < n) {
                    sb.append(next);
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
            } else {
                if (c == '/' && next == '/') {
                    inLineComment = true;
                    i++;
                } else if (c == '/' && next == '*') {
                    inBlockComment = true;
                    i++;
                } else {
                    sb.append(c);
                    if (c == '"') {
                        inString = true;
                    } else if (c == '\'') {
                        inChar = true;
                    }
                }
            }
        }
        return sb.toString();
    }
}
