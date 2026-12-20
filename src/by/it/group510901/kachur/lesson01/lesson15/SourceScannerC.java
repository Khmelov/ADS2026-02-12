package by.it.group510901.kachur.lesson01.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int COPY_THRESHOLD = 10;

    private record ProcessedFile(String relativePath, String normalized) {
    }

    private enum State {
        NORMAL,
        IN_STRING,
        IN_CHAR,
        LINE_COMMENT,
        BLOCK_COMMENT
    }

    private static final class LevenshteinBuffer {
        private int[] prev = new int[256];
        private int[] curr = new int[256];

        int boundedDistance(String a, String b, int threshold) {
            if (a.equals(b)) {
                return 0;
            }

            int aStart = 0;
            int aEnd = a.length();
            int bStart = 0;
            int bEnd = b.length();

            while (aStart < aEnd && bStart < bEnd && a.charAt(aStart) == b.charAt(bStart)) {
                aStart++;
                bStart++;
            }
            while (aStart < aEnd && bStart < bEnd && a.charAt(aEnd - 1) == b.charAt(bEnd - 1)) {
                aEnd--;
                bEnd--;
            }

            int m = aEnd - aStart;
            int n = bEnd - bStart;

            if (m == 0) {
                return Math.min(n, threshold);
            }
            if (n == 0) {
                return Math.min(m, threshold);
            }
            if (Math.abs(m - n) >= threshold) {
                return threshold;
            }

            int needed = n + 1;
            if (prev.length < needed) {
                int newSize = Math.max(needed, prev.length * 2);
                prev = new int[newSize];
                curr = new int[newSize];
            }

            final int inf = threshold + 1;
            int initLimit = Math.min(n, threshold);
            Arrays.fill(prev, 0, Math.min(needed, initLimit + 2), inf);
            for (int j = 0; j <= initLimit; j++) {
                prev[j] = j;
            }

            for (int i = 1; i <= m; i++) {
                int from = Math.max(1, i - threshold);
                int to = Math.min(n, i + threshold);

                int clearStart = Math.max(0, from - 1);
                int clearEnd = Math.min(needed, to + 2);
                Arrays.fill(curr, clearStart, clearEnd, inf);

                int rowMin = inf;
                if (i <= threshold) {
                    curr[0] = i;
                    rowMin = i;
                }

                char ca = a.charAt(aStart + i - 1);
                for (int j = from; j <= to; j++) {
                    int cost = (ca == b.charAt(bStart + j - 1)) ? 0 : 1;
                    int sub = prev[j - 1] + cost;
                    int del = prev[j] + 1;
                    int ins = curr[j - 1] + 1;
                    int best = sub < del ? sub : del;
                    int val = best < ins ? best : ins;
                    curr[j] = val;
                    if (val < rowMin) {
                        rowMin = val;
                    }
                }

                if (rowMin >= threshold) {
                    return threshold;
                }

                int[] tmp = prev;
                prev = curr;
                curr = tmp;
            }

            return Math.min(prev[n], threshold);
        }
    }

    public static void main(String[] args) {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path srcPath = Paths.get(src).toAbsolutePath().normalize();

        if (!Files.isDirectory(srcPath)) {
            return;
        }

        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);

        List<ProcessedFile> files = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(srcPath)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .forEach(p -> collectFile(p, srcPath, decoder, files));
        } catch (IOException ignored) {
        }

        files.sort(Comparator.comparing(ProcessedFile::relativePath));

        int count = files.size();
        List<List<String>> copiesByIndex = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            copiesByIndex.add(new ArrayList<>());
        }

        LevenshteinBuffer buffer = new LevenshteinBuffer();
        for (int i = 0; i < count; i++) {
            ProcessedFile first = files.get(i);
            String textA = first.normalized();
            String pathA = first.relativePath();

            for (int j = i + 1; j < count; j++) {
                ProcessedFile second = files.get(j);
                int dist = buffer.boundedDistance(textA, second.normalized(), COPY_THRESHOLD);
                if (dist < COPY_THRESHOLD) {
                    copiesByIndex.get(i).add(second.relativePath());
                    copiesByIndex.get(j).add(pathA);
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            List<String> copies = copiesByIndex.get(i);
            if (!copies.isEmpty()) {
                copies.sort(Comparator.naturalOrder());
                out.append(files.get(i).relativePath()).append('\n');
                for (String copy : copies) {
                    out.append(copy).append('\n');
                }
            }
        }
        System.out.print(out);
    }

    private static void collectFile(Path filePath,
                                    Path srcPath,
                                    CharsetDecoder decoder,
                                    List<ProcessedFile> files) {
        String relPath = srcPath.relativize(filePath.toAbsolutePath().normalize()).toString();
        String content;
        try {
            content = readStrictUtf8(filePath, decoder);
        } catch (MalformedInputException e) {
            System.err.println("MalformedInputException in " + relPath);
            return;
        } catch (IOException e) {
            return;
        }

        if (content.contains("@Test") || content.contains("org.junit.Test")) {
            return;
        }

        String noComments = removeCommentsLinear(content);
        String noPkgImports = removePackageAndImportsLinear(noComments);
        String normalized = collapseLowCodeAndTrim(noPkgImports);
        files.add(new ProcessedFile(relPath, normalized));
    }

    private static String readStrictUtf8(Path path, CharsetDecoder decoder) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        decoder.reset();
        return decoder.decode(ByteBuffer.wrap(bytes)).toString();
    }

    private static String removeCommentsLinear(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);
        State state = State.NORMAL;
        boolean escaped = false;

        for (int i = 0; i < n; i++) {
            char ch = text.charAt(i);
            char next = (i + 1 < n) ? text.charAt(i + 1) : '\0';

            switch (state) {
                case NORMAL -> {
                    if (ch == '"') {
                        state = State.IN_STRING;
                        escaped = false;
                        out.append(ch);
                    } else if (ch == '\'') {
                        state = State.IN_CHAR;
                        escaped = false;
                        out.append(ch);
                    } else if (ch == '/' && next == '/') {
                        state = State.LINE_COMMENT;
                        i++;
                    } else if (ch == '/' && next == '*') {
                        state = State.BLOCK_COMMENT;
                        i++;
                    } else {
                        out.append(ch);
                    }
                }
                case IN_STRING -> {
                    out.append(ch);
                    if (escaped) {
                        escaped = false;
                    } else if (ch == '\\') {
                        escaped = true;
                    } else if (ch == '"') {
                        state = State.NORMAL;
                    }
                }
                case IN_CHAR -> {
                    out.append(ch);
                    if (escaped) {
                        escaped = false;
                    } else if (ch == '\\') {
                        escaped = true;
                    } else if (ch == '\'') {
                        state = State.NORMAL;
                    }
                }
                case LINE_COMMENT -> {
                    if (ch == '\n') {
                        state = State.NORMAL;
                        out.append(ch);
                    }
                }
                case BLOCK_COMMENT -> {
                    if (ch == '*' && next == '/') {
                        state = State.NORMAL;
                        i++;
                    }
                }
            }
        }
        return out.toString();
    }

    private static String removePackageAndImportsLinear(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int lineStart = 0;

        for (int i = 0; i <= n; i++) {
            if (i == n || text.charAt(i) == '\n') {
                int lineEnd = (i > lineStart && text.charAt(i - 1) == '\r') ? i - 1 : i;
                int first = lineStart;
                while (first < lineEnd && text.charAt(first) <= ' ') {
                    first++;
                }

                if (!isPackageOrImport(text, first, lineEnd)) {
                    sb.append(text, lineStart, i);
                    if (i < n) {
                        sb.append('\n');
                    }
                }
                lineStart = i + 1;
            }
        }
        return sb.toString();
    }

    private static boolean isPackageOrImport(String text, int start, int end) {
        int len = end - start;
        if (len >= 8 && text.startsWith("package ", start)) {
            return true;
        }
        if (len == 8 && text.startsWith("package;", start)) {
            return true;
        }
        if (len >= 7 && text.startsWith("import ", start)) {
            return true;
        }
        return len == 7 && text.startsWith("import;", start);
    }

    private static String collapseLowCodeAndTrim(String text) {
        int n = text.length();
        StringBuilder out = new StringBuilder(n);
        boolean wasLowCode = false;

        for (int i = 0; i < n; i++) {
            char ch = text.charAt(i);
            if (ch < 33) {
                if (!wasLowCode) {
                    out.append(' ');
                    wasLowCode = true;
                }
            } else {
                out.append(ch);
                wasLowCode = false;
            }
        }
        return out.toString().trim();
    }
}