package by.it.group510901.chernyavskaya.lesson15;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class SourceScannerB {

    record FileInfo(String path, int size) {}

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(root)) {
            paths = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }

        List<FileInfo> results = new ArrayList<>(paths.parallelStream()
                .map(p -> processFile(root, p))
                .filter(Objects::nonNull)
                .toList());

        results.sort(Comparator.comparingInt(FileInfo::size).thenComparing(FileInfo::path));

        StringBuilder out = new StringBuilder(results.size() * 48);
        for (FileInfo info : results) {
            out.append(info.size).append(' ').append(info.path).append('\n');
        }
        System.out.print(out);
    }

    private static FileInfo processFile(Path root, Path path) {
        try {
            byte[] b = Files.readAllBytes(path);
            if (isTest(b)) return null;
            int size = calcCleanSize(b);
            return new FileInfo(root.relativize(path).toString(), size);
        } catch (IOException e) {
            return null;
        }
    }

    private static boolean isTest(byte[] b) {
        int n = b.length;
        for (int i = 0; i < n; i++) {
            if (b[i] == '@' && i + 4 < n && b[i + 1] == 'T' && b[i + 2] == 'e' && b[i + 3] == 's' && b[i + 4] == 't') {
                return true;
            }
            if (b[i] == 'o' && i + 13 < n && b[i + 1] == 'r' && b[i + 2] == 'g' && b[i + 3] == '.'
                    && b[i + 4] == 'j' && b[i + 5] == 'u' && b[i + 6] == 'n' && b[i + 7] == 'i'
                    && b[i + 8] == 't' && b[i + 9] == '.' && b[i + 10] == 'T' && b[i + 11] == 'e'
                    && b[i + 12] == 's' && b[i + 13] == 't') {
                return true;
            }
        }
        return false;
    }

    private static int calcCleanSize(byte[] b) {
        int n = b.length;
        byte[] noCom = new byte[n];
        int cLen = 0;
        boolean inStr = false, inChar = false, inLine = false, inBlock = false;

        for (int i = 0; i < n; i++) {
            byte c = b[i];
            byte next = (i + 1 < n) ? b[i + 1] : 0;

            if (inLine) {
                if (c == '\n') { inLine = false; noCom[cLen++] = c; }
            } else if (inBlock) {
                if (c == '*' && next == '/') { inBlock = false; i++; }
            } else if (inStr || inChar) {
                noCom[cLen++] = c;
                if (c == '\\' && i + 1 < n) { noCom[cLen++] = next; i++; }
                else if (inStr && c == '"') inStr = false;
                else if (inChar && c == '\'') inChar = false;
            } else if (c == '/' && next == '/') {
                inLine = true; i++;
            } else if (c == '/' && next == '*') {
                inBlock = true; i++;
            } else {
                if (c == '"') inStr = true;
                if (c == '\'') inChar = true;
                noCom[cLen++] = c;
            }
        }

        byte[] out = new byte[cLen];
        int len = 0;
        int lineStart = 0;
        for (int i = 0; i <= cLen; i++) {
            if (i == cLen || noCom[i] == '\n') {
                int p = lineStart;
                while (p < i && (noCom[p] & 0xFF) <= 32) p++;
                if (p < i && !startsWith(noCom, p, i, "package ") && !startsWith(noCom, p, i, "import ")) {
                    int copyLen = i - lineStart;
                    System.arraycopy(noCom, lineStart, out, len, copyLen);
                    len += copyLen;
                    if (i < cLen) out[len++] = '\n';
                }
                lineStart = i + 1;
            }
        }
        int start = 0, end = len;
        while (start < end && (out[start] & 0xFF) < 33) start++;
        while (end > start && (out[end - 1] & 0xFF) < 33) end--;
        return end - start;
    }

    private static boolean startsWith(byte[] b, int pos, int limit, String prefix) {
        int m = prefix.length();
        if (pos + m > limit) return false;
        for (int k = 0; k < m; k++) {
            if (b[pos + k] != (byte) prefix.charAt(k)) return false;
        }
        return true;
    }
}