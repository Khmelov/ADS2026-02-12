package by.it.group510901.chernyavskaya.lesson15;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    record FileData(String path, byte[] data, int[] freq) {}

    private static final ThreadLocal<int[][]> DP_BUF = ThreadLocal.withInitial(() -> new int[2][65536]);

    public static void main(String[] args) throws IOException {
        Path root = Path.of(System.getProperty("user.dir"), "src");
        List<Path> paths;
        try (Stream<Path> walk = Files.walk(root)) {
            paths = walk.filter(p -> p.toString().endsWith(".java")).toList();
        }

        List<FileData> files = new ArrayList<>(paths.parallelStream()
                .map(p -> processFile(root, p))
                .filter(Objects::nonNull)
                .toList());

        files.sort(Comparator.comparingInt(f -> f.data.length));
        int n = files.size();

        List<List<String>> allCopies = new ArrayList<>(n);
        for (int i = 0; i < n; i++) allCopies.add(Collections.synchronizedList(new ArrayList<>()));

        IntStream.range(0, n).parallel().forEach(i -> {
            FileData f1 = files.get(i);
            int len1 = f1.data.length;
            for (int j = i + 1; j < n; j++) {
                FileData f2 = files.get(j);
                if (f2.data.length - len1 >= 10) break;

                if (quickFreqCheck(f1.freq, f2.freq) && isCopy(f1.data, f2.data)) {
                    allCopies.get(i).add(f2.path);
                    allCopies.get(j).add(f1.path);
                }
            }
        });

        List<String> output = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            List<String> copies = allCopies.get(i);
            if (!copies.isEmpty()) {
                copies.sort(Comparator.naturalOrder());
                output.add(files.get(i).path + "\n" + String.join("\n", copies));
            }
        }

        output.sort(Comparator.naturalOrder());
        StringBuilder sb = new StringBuilder();
        for (String block : output) sb.append(block).append('\n');
        System.out.print(sb);
    }

    private static FileData processFile(Path root, Path path) {
        try {
            byte[] b = Files.readAllBytes(path);
            if (isTest(b)) return null;

            byte[] cleaned = cleanAndNormalize(b);
            int[] freq = new int[256];
            for (byte x : cleaned) freq[x & 0xFF]++;
            return new FileData(root.relativize(path).toString(), cleaned, freq);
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

    private static boolean quickFreqCheck(int[] f1, int[] f2) {
        int diff = 0;
        for (int k = 0; k < 256; k++) {
            diff += Math.abs(f1[k] - f2[k]);
            if (diff >= 20) return false;
        }
        return true;
    }

    private static byte[] cleanAndNormalize(byte[] b) {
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
        boolean lastSpace = true;
        int lineStart = 0;

        for (int i = 0; i <= cLen; i++) {
            if (i == cLen || noCom[i] == '\n') {
                int p = lineStart;
                while (p < i && (noCom[p] & 0xFF) <= 32 && noCom[p] != '\n') p++;
                if (!startsWith(noCom, p, i, "package ") && !startsWith(noCom, p, i, "import ")) {
                    for (int k = lineStart; k < i; k++) {
                        byte c = noCom[k];
                        if ((c & 0xFF) < 33) {
                            if (!lastSpace) { out[len++] = ' '; lastSpace = true; }
                        } else {
                            out[len++] = c;
                            lastSpace = false;
                        }
                    }
                    if (!lastSpace) { out[len++] = ' '; lastSpace = true; }
                }
                lineStart = i + 1;
            }
        }
        if (len > 0 && out[len - 1] == ' ') len--;
        return Arrays.copyOf(out, len);
    }

    private static boolean startsWith(byte[] b, int pos, int limit, String prefix) {
        int m = prefix.length();
        if (pos + m > limit) return false;
        for (int k = 0; k < m; k++) {
            if (b[pos + k] != (byte) prefix.charAt(k)) return false;
        }
        return true;
    }

    private static boolean isCopy(byte[] s1, byte[] s2) {
        if (Arrays.equals(s1, s2)) return true;
        int len1 = s1.length, len2 = s2.length;
        if (Math.abs(len1 - len2) >= 10) return false;

        int[][] bufs = DP_BUF.get();
        if (bufs[0].length <= len2) {
            bufs[0] = new int[len2 + 1024];
            bufs[1] = new int[len2 + 1024];
        }
        int[] prev = bufs[0];
        int[] curr = bufs[1];

        Arrays.fill(prev, 0, len2 + 1, 10);
        for (int j = 0; j <= Math.min(len2, 9); j++) prev[j] = j;

        for (int i = 1; i <= len1; i++) {
            int from = Math.max(1, i - 9);
            int to = Math.min(len2, i + 9);
            curr[from - 1] = (i < 10 && from == 1) ? i : 10;
            if (to + 1 <= len2) curr[to + 1] = 10;
            int minInRow = 10;
            byte c1 = s1[i - 1];

            for (int j = from; j <= to; j++) {
                int cost = (c1 == s2[j - 1]) ? 0 : 1;
                int val = Math.min(Math.min(prev[j] + 1, curr[j - 1] + 1), prev[j - 1] + cost);
                curr[j] = val;
                if (val < minInRow) minInRow = val;
            }
            if (minInRow >= 10) return false;

            int[] tmp = prev; prev = curr; curr = tmp;
        }
        return prev[len2] < 10;
    }
}