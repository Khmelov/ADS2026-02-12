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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class SourceScannerC {

    private static final String TEST_MARKER = "@" + "Test";
    private static final String JUNIT_MARKER = "org.junit." + "Test";
    private static final int MAX_DISTANCE = 9;

    private static class FileData {
        String path;
        String normalizedText;

        FileData(String path, String normalizedText) {
            this.path = path;
            this.normalizedText = normalizedText;
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;

        File root = new File(src);
        List<File> javaFiles = new ArrayList<>();
        collectJavaFiles(root, javaFiles);

        List<FileData> files = javaFiles.parallelStream()
                .map(file -> {
                    try {
                        byte[] bytes = readAllBytesFast(file);
                        String raw = decodeIgnoreMalformed(bytes);

                        if (raw.contains(TEST_MARKER) || raw.contains(JUNIT_MARKER)) {
                            return null;
                        }

                        String text = removeComments(raw);
                        text = removePackageAndImports(text);
                        text = normalizeWhitespace(text);

                        String relativePath = root.toPath().relativize(file.toPath()).toString();
                        return new FileData(relativePath, text);
                    } catch (IOException e) {
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        files.sort(Comparator.comparing(f -> f.path));

        Map<Integer, List<Integer>> buckets = new HashMap<>();
        for (int i = 0; i < files.size(); i++) {
            int len = files.get(i).normalizedText.length();
            buckets.computeIfAbsent(len, k -> new ArrayList<>()).add(i);
        }

        Map<String, List<String>> copies = new HashMap<>();

        for (int i = 0; i < files.size(); i++) {
            FileData fi = files.get(i);
            int len = fi.normalizedText.length();

            for (int d = -MAX_DISTANCE; d <= MAX_DISTANCE; d++) {
                List<Integer> bucket = buckets.get(len + d);
                if (bucket == null) continue;

                for (int j : bucket) {
                    if (j >= i) continue;

                    FileData fj = files.get(j);
                    int dist = levenshteinWithin(fi.normalizedText, fj.normalizedText, MAX_DISTANCE);

                    if (dist <= MAX_DISTANCE) {
                        copies.computeIfAbsent(fi.path, k -> new ArrayList<>()).add(fj.path);
                        copies.computeIfAbsent(fj.path, k -> new ArrayList<>()).add(fi.path);
                    }
                }
            }
        }

        List<String> sortedHeaders = new ArrayList<>(copies.keySet());
        sortedHeaders.sort(String::compareTo);

        for (String header : sortedHeaders) {
            System.out.println(header);
            List<String> list = copies.get(header);
            list.sort(String::compareTo);
            for (String copy : list) {
                System.out.println(copy);
            }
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
            } else if (c == '\'') {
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
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                i += 2;
                while (i < n && text.charAt(i) != '\n' && text.charAt(i) != '\r') {
                    i++;
                }
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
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
            } else {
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

    private static String normalizeWhitespace(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        boolean inSpace = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 33) {
                if (!inSpace) {
                    sb.append(' ');
                    inSpace = true;
                }
            } else {
                sb.append(c);
                inSpace = false;
            }
        }

        return sb.toString().trim();
    }

    private static int levenshteinWithin(String s1, String s2, int limit) {
        int m = s1.length();
        int n = s2.length();

        if (Math.abs(m - n) > limit) return limit + 1;

        int[] dp = new int[n + 1];
        for (int j = 0; j <= n; j++) dp[j] = j;

        for (int i = 1; i <= m; i++) {
            int prevDiag = dp[0];
            dp[0] = i;

            int from = Math.max(1, i - limit);
            int to = Math.min(n, i + limit);

            if (from > 1) dp[from - 1] = limit + 1;

            int minRow = dp[0];
            char c1 = s1.charAt(i - 1);

            for (int j = from; j <= to; j++) {
                int temp = dp[j];
                int cost = (c1 == s2.charAt(j - 1)) ? 0 : 1;
                int val = Math.min(Math.min(dp[j] + 1, dp[j - 1] + 1), prevDiag + cost);
                dp[j] = val;
                if (val < minRow) minRow = val;
                prevDiag = temp;
            }

            if (to < n) dp[to + 1] = limit + 1;
            if (minRow > limit) return limit + 1;
        }

        return dp[n];
    }
}