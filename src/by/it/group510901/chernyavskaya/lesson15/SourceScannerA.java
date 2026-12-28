package by.it.group510901.chernyavskaya.lesson15;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class SourceScannerA {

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
        byte[] out = new byte[n];
        int len = 0;
        int lineStart = 0;

        for (int i = 0; i <= n; i++) {
            if (i == n || b[i] == '\n') {
                int p = lineStart;
                while (p < i && (b[p] & 0xFF) <= 32 && b[p] != '\n') p++;
                if (!startsWith(b, p, i, "package ") && !startsWith(b, p, i, "import ")) {
                    int copyLen = i - lineStart;
                    System.arraycopy(b, lineStart, out, len, copyLen);
                    len += copyLen;
                    if (i < n) out[len++] = '\n';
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