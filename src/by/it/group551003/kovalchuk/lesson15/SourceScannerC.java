package by.it.group551003.kovalchuk.lesson15;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class SourceScannerC {

    private static final int K = 9;

    /** Рабочие массивы для расстояния Левенштейна (по одному набору на поток). */
    private static final class Buf {
        int[] a = new int[0];
        int[] b = new int[0];

        void ensure(int size) {
            if (a.length < size) {
                a = new int[size];
                b = new int[size];
            }
        }
    }

    private static final ThreadLocal<Buf> BUFFERS = ThreadLocal.withInitial(Buf::new);

    static boolean maybeClose(short[] x, short[] y, int k) {
        int d = 0;
        int limit = 2 * k;
        for (int c = 0; c < 128; c++) {
            d += Math.abs(x[c] - y[c]);
            if (d > limit) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) throws IOException {
        String src = System.getProperty("user.dir")
                + File.separator + "src" + File.separator;
        Path root = Paths.get(src);
        if (!Files.isDirectory(root)) {
            return;
        }

        List<Path> files;
        try (Stream<Path> walk = Files.walk(root)) {
            files = walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().endsWith(".java"))
                    .collect(Collectors.toList());
        }

        final int total = files.size();
        final String[] pAll = new String[total];
        final String[] tAll = new String[total];
        IntStream.range(0, total).parallel().forEach(i -> {
            try {
                Path file = files.get(i);
                String text = decode(Files.readAllBytes(file));
                if (text.contains("@Test") || text.contains("org.junit.Test")) {
                    return;
                }
                text = removeComments(text);
                text = removePackageAndImports(text);
                text = collapseAndTrim(text);
                pAll[i] = root.relativize(file).toString();
                tAll[i] = text;
            } catch (IOException ignored) {
            }
        });
        List<String> paths = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            if (pAll[i] != null) {
                paths.add(pAll[i]);
                texts.add(tAll[i]);
            }
        }

        final int n = paths.size();
        if (n == 0) {
            return;
        }

        // Сортировка по длине
        Integer[] ord = new Integer[n];
        for (int i = 0; i < n; i++) {
            ord[i] = i;
        }
        Arrays.sort(ord, (x, y) -> Integer.compare(texts.get(x).length(), texts.get(y).length()));

        String[] sorted = new String[n];
        for (int i = 0; i < n; i++) {
            sorted[i] = texts.get(ord[i]);
        }

        final short[][] hist = new short[n][128];
        IntStream.range(0, n).parallel().forEach(i -> {
            String s = sorted[i];
            short[] h = hist[i];
            for (int j = 0; j < s.length(); j++) {
                h[s.charAt(j) & 127]++;
            }
        });

        int[][] found = new int[n][];
        IntStream.range(0, n).parallel().forEach(p -> {
            String a = sorted[p];
            int la = a.length();
            Buf buf = BUFFERS.get();
            List<Integer> list = null;
            for (int q = p + 1; q < n; q++) {
                String b = sorted[q];
                if (b.length() - la > K) {
                    break;
                }
                if (!maybeClose(hist[p], hist[q], K)) {
                    continue;
                }
                if (bounded(a, b, K, buf) <= K) {
                    if (list == null) {
                        list = new ArrayList<>();
                    }
                    list.add(q);
                }
            }
            if (list != null) {
                found[p] = list.stream().mapToInt(Integer::intValue).toArray();
            }
        });

        Map<String, TreeSet<String>> copies = new TreeMap<>();
        for (int p = 0; p < n; p++) {
            if (found[p] == null) {
                continue;
            }
            String pa = paths.get(ord[p]);
            for (int q : found[p]) {
                String pb = paths.get(ord[q]);
                copies.computeIfAbsent(pa, k -> new TreeSet<>()).add(pb);
                copies.computeIfAbsent(pb, k -> new TreeSet<>()).add(pa);
            }
        }

        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, TreeSet<String>> e : copies.entrySet()) {
            out.append(e.getKey()).append('\n');
            for (String c : e.getValue()) {
                out.append(c).append('\n');
            }
        }
        System.out.print(out);
    }

    private static String decode(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            return new String(bytes, StandardCharsets.ISO_8859_1);
        }
    }

    static int bounded(String s, String t, int k, Buf buf) {
        final int inf = k + 1;
        int la = s.length();
        int lb = t.length();
        if (Math.abs(la - lb) > k) {
            return inf;
        }

        int pre = 0;
        int min = Math.min(la, lb);
        while (pre < min && s.charAt(pre) == t.charAt(pre)) {
            pre++;
        }
        int ea = la;
        int eb = lb;
        while (ea > pre && eb > pre && s.charAt(ea - 1) == t.charAt(eb - 1)) {
            ea--;
            eb--;
        }

        int n = ea - pre;
        int m = eb - pre;
        if (n > m) {
            String x = s;
            s = t;
            t = x;
            int y = n;
            n = m;
            m = y;
        }
        if (n == 0) {
            return Math.min(m, inf);
        }

        buf.ensure(m + 2);
        int[] prev = buf.a;
        int[] cur = buf.b;

        int top = Math.min(m, k);
        for (int j = 0; j <= top; j++) {
            prev[j] = j;
        }
        if (top + 1 <= m) {
            prev[top + 1] = inf;
        }

        for (int i = 1; i <= n; i++) {
            int lo = Math.max(1, i - k);
            int hi = Math.min(m, i + k);
            int rowMin = inf;
            if (lo == 1) {
                cur[0] = Math.min(i, inf);
                rowMin = cur[0];
            } else {
                cur[lo - 1] = inf;
            }
            char ci = s.charAt(pre + i - 1);
            for (int j = lo; j <= hi; j++) {
                int v = prev[j - 1] + (ci == t.charAt(pre + j - 1) ? 0 : 1);
                int up = prev[j] + 1;
                if (up < v) {
                    v = up;
                }
                int left = cur[j - 1] + 1;
                if (left < v) {
                    v = left;
                }
                if (v > inf) {
                    v = inf;
                }
                cur[j] = v;
                if (v < rowMin) {
                    rowMin = v;
                }
            }
            if (hi + 1 <= m) {
                cur[hi + 1] = inf;
            }
            if (rowMin > k) {
                return inf;
            }
            int[] tmp = prev;
            prev = cur;
            cur = tmp;
        }
        return Math.min(prev[m], inf);
    }

    /** Удаляет // и block-комментарии за один проход, не трогая строки, символы и text block. */
    static String removeComments(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        int i = 0;
        while (i < n) {
            char c = s.charAt(i);
            if (c == '/' && i + 1 < n) {
                char d = s.charAt(i + 1);
                if (d == '/') {
                    i += 2;
                    while (i < n && s.charAt(i) != '\n' && s.charAt(i) != '\r') {
                        i++;
                    }
                    continue;
                }
                if (d == '*') {
                    int e = s.indexOf("*/", i + 2);
                    i = e < 0 ? n : e + 2;
                    continue;
                }
            }
            if (c == '"' && s.startsWith("\"\"\"", i)) {
                int j = i + 3;
                while (j < n) {
                    char x = s.charAt(j);
                    if (x == '\\') {
                        j += 2;
                    } else if (x == '"' && s.startsWith("\"\"\"", j)) {
                        j += 3;
                        break;
                    } else {
                        j++;
                    }
                }
                j = Math.min(j, n);
                sb.append(s, i, j);
                i = j;
                continue;
            }
            if (c == '"' || c == '\'') {
                int j = i + 1;
                while (j < n) {
                    char x = s.charAt(j);
                    if (x == '\\') {
                        j += 2;
                    } else if (x == c) {
                        j++;
                        break;
                    } else if (x == '\n' || x == '\r') {
                        break;
                    } else {
                        j++;
                    }
                }
                j = Math.min(j, n);
                sb.append(s, i, j);
                i = j;
                continue;
            }
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /** Удаляет package и все import за один проход. */
    static String removePackageAndImports(String text) {
        int n = text.length();
        StringBuilder sb = new StringBuilder(n);
        int pos = 0;
        while (pos < n) {
            int nl = text.indexOf('\n', pos);
            int end = nl < 0 ? n : nl + 1;

            int q = pos;
            while (q < end && text.charAt(q) < 33) {
                q++;
            }

            int kwLen = 0;
            if (q < end) {
                if (isKeyword(text, q, "package")) {
                    kwLen = 7;
                } else if (isKeyword(text, q, "import")) {
                    kwLen = 6;
                }
            }

            if (kwLen == 0) {
                sb.append(text, pos, end);
                pos = end;
                continue;
            }

            int semi = text.indexOf(';', q + kwLen);
            if (semi < 0) {
                break;
            }
            int after = semi + 1;
            int lineEnd = text.indexOf('\n', after);
            lineEnd = lineEnd < 0 ? n : lineEnd + 1;

            boolean restBlank = true;
            for (int i = after; i < lineEnd; i++) {
                if (text.charAt(i) >= 33) {
                    restBlank = false;
                    break;
                }
            }
            pos = restBlank ? lineEnd : after;
        }
        return sb.toString();
    }

    private static boolean isKeyword(String s, int at, String kw) {
        int e = at + kw.length();
        return e < s.length() && s.startsWith(kw, at) && s.charAt(e) < 33;
    }

    /** Заменяет каждую последовательность символов с кодом < 33 на один пробел и делает trim(). */
    static String collapseAndTrim(String s) {
        int n = s.length();
        StringBuilder sb = new StringBuilder(n);
        boolean pending = false;
        for (int i = 0; i < n; i++) {
            char c = s.charAt(i);
            if (c < 33) {
                pending = true;
            } else {
                if (pending && sb.length() > 0) {
                    sb.append(' ');
                }
                pending = false;
                sb.append(c);
            }
        }
        return sb.toString();
    }
}

