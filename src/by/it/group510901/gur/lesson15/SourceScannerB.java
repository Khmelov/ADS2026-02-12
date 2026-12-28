package by.it.group510901.gur.lesson15;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerB {

    private static final String TEST_MARKER = "@" + "Test";
    private static final String JUNIT_MARKER = "org.junit." + "Test";

    private static class Result {
        long size;
        String path;

        Result(long size, String path) {
            this.size = size;
            this.path = path;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        File root = new File(src);
        List<File> javaFiles = new ArrayList<>();
        collectJavaFiles(root, javaFiles);

        List<Result> results = javaFiles.parallelStream()
                .map(file -> {
                    try {
                        byte[] bytes = readAllBytesFast(file);
                        String raw = decodeIgnoreMalformed(bytes);

                        if (raw.contains(TEST_MARKER) || raw.contains(JUNIT_MARKER)) {
                            return null;
                        }

                        String text = removeComments(raw);
                        text = removePackageAndImports(text);
                        text = removeEmptyLines(text);
                        text = trimControlChars(text);

                        long size = text.getBytes(StandardCharsets.UTF_8).length;
                        String relativePath = root.toPath().relativize(file.toPath()).toString();

                        return new Result(size, relativePath);
                    } catch (IOException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        results.sort(Comparator
                .comparingLong((Result r) -> r.size)
                .thenComparing(r -> r.path));

        for (Result r : results) {
            System.out.println(r.size + " " + r.path);
        }
    }

    private static void collectJavaFiles(File dir, List<File> out) {
        File[] list = dir.listFiles();
        if (list == null) return;

        for (File f : list) {
            if (f.isDirectory()) {
                collectJavaFiles(f, out);
            } else if (f.getName().endsWith(".java")) {
                out.add(f);
            }
        }
    }

    private static byte[] readAllBytesFast(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }

    private static String decodeIgnoreMalformed(byte[] bytes) {
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE);

        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private static String removeComments(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        int n = text.length();
        int i = 0;

        while (i < n) {
            char c = text.charAt(i);

            // Строковый литерал
            if (c == '"') {
                sb.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    sb.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (ch == '"') {
                        break;
                    }
                }
            }
            // Символьный литерал
            else if (c == '\'') {
                sb.append(c);
                i++;
                while (i < n) {
                    char ch = text.charAt(i);
                    sb.append(ch);
                    i++;
                    if (ch == '\\' && i < n) {
                        sb.append(text.charAt(i));
                        i++;
                    } else if (ch == '\'') {
                        break;
                    }
                }
            }
            // Однострочный комментарий //
            else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;
                }
            }
            // Многострочный комментарий /* ... */
            else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                i += 2;
                while (i < n) {
                    if (text.charAt(i) == '\n') {
                        sb.append('\n');
                    }
                    if (text.charAt(i) == '*' && i + 1 < n && text.charAt(i + 1) == '/') {
                        i += 2;
                        break;
                    }
                    i++;
                }
            }
            else {
                sb.append(c);
                i++;
            }
        }

        return sb.toString();
    }

    private static String removePackageAndImports(String text) {
        String[] lines = text.split("\r?\n", -1);
        StringBuilder sb = new StringBuilder(text.length());
        boolean first = true;

        for (String line : lines) {
            String trimmed = line.trim();
            boolean skip = trimmed.startsWith("package ")
                    || trimmed.equals("package;")
                    || trimmed.startsWith("import ")
                    || trimmed.startsWith("import static ");

            if (!skip) {
                if (!first) sb.append('\n');
                sb.append(line);
                first = false;
            }
        }

        return sb.toString();
    }

    private static String removeEmptyLines(String text) {
        String[] lines = text.split("\r?\n", -1);
        StringBuilder sb = new StringBuilder(text.length());
        boolean first = true;

        for (String line : lines) {
            if (!line.trim().isEmpty()) {
                if (!first) sb.append('\n');
                sb.append(line);
                first = false;
            }
        }

        return sb.toString();
    }

    private static String trimControlChars(String text) {
        int start = 0;
        int end = text.length();

        while (start < end && text.charAt(start) < 33) {
            start++;
        }

        while (end > start && text.charAt(end - 1) < 33) {
            end--;
        }

        return text.substring(start, end);
    }
}