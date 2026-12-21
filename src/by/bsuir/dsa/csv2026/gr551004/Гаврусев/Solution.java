package by.bsuir.dsa.csv2026.gr551004.Гаврусев;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        FastScanner in = new FastScanner(System.in);
        int n = in.nextInt();
        int m = in.nextInt();
        long k = in.nextLong();
        long c = in.nextLong();

        long[] a = new long[n + 1];
        long maxA = 0;
        for (int i = 1; i <= n; i++) {
            a[i] = in.nextLong();
            if (a[i] > maxA) maxA = a[i];
        }
        if (maxA > k) {                     // такая запись не влезает ни в один кадр
            System.out.println(-1);
            return;
        }

        long[] pref = new long[n + 1];
        for (int i = 1; i <= n; i++) pref[i] = pref[i - 1] + a[i];

        // lo[b] = наименьшее p, при котором нагрузка кадра [p+1..b] не больше K
        int[] lo = new int[n + 1];
        int q = 0;
        for (int b = 1; b <= n; b++) {
            while (pref[b] - pref[q] > k) q++;
            lo[b] = q;
        }

        // right[p] = последний b, для которого p допустим:
        //            min(p + M, max{ b : lo[b] <= p })
        int[] right = new int[n + 1];
        for (int p = 0; p <= n; p++) {
            int lowIdx = 1, highIdx = n, last = 0;
            while (lowIdx <= highIdx) {
                int mid = (lowIdx + highIdx) >>> 1;
                if (lo[mid] <= p) {
                    last = mid;
                    lowIdx = mid + 1;
                } else {
                    highIdx = mid - 1;
                }
            }
            long window = (long) p + m;
            right[p] = (int) Math.min(window, last);
        }

        long[] dp = new long[n + 1];
        int[] cand = new int[n + 1];     // кандидат-предшественник
        long[] start = new long[n + 1];  // первый b, где он оптимален
        long[] end = new long[n + 1];    // последний b, где он допустим
        int head = 0, tail = 0;

        for (int b = 1; b <= n; b++) {
            int j = b - 1;               // dp[j] уже подсчитано
            if ((long) j + 1 <= right[j]) {
                while (tail > head) {
                    int t = tail - 1;
                    long from = Math.max(start[t], (long) j + 1);
                    if (from > end[t]) {
                        tail--;          // хвост уже не пригодится
                        continue;
                    }
                    if (value(dp, j, from, c) <= value(dp, cand[t], from, c)) {
                        tail--;          // j доминирует хвост навсегда
                        continue;
                    }
                    break;
                }
                long pos;
                if (tail == head) {
                    pos = (long) j + 1;
                } else {
                    int t = tail - 1;
                    long from = Math.max(start[t], (long) j + 1);
                    long hi = Math.min(end[t], right[j]);
                    if (from > hi) {
                        pos = hi + 1;
                    } else {
                        pos = firstBetter(dp, j, cand[t], c, from, hi);
                        if (pos <= hi) end[t] = pos - 1;
                    }
                }
                if (pos <= right[j]) {
                    cand[tail] = j;
                    start[tail] = pos;
                    end[tail] = right[j];
                    tail++;
                }
            }

            long left = Math.max(lo[b], (long) b - m);
            while (head < tail && ((long) cand[head] < left || end[head] < b)) head++;

            int best = cand[head];
            long t = b - best;
            dp[b] = dp[best] + c + t * (t + 1) / 2;
        }

        System.out.println(dp[n]);
    }

    /** Стоимость кадра best+1 .. b. */
    private static long value(long[] dp, int p, long b, long c) {
        long t = b - p;
        return dp[p] + c + t * (t + 1) / 2;
    }

    /** Наименьший x из [from, hi], где jNew не хуже jOld; иначе hi + 1. */
    private static long firstBetter(long[] dp, int jNew, int jOld,
                                    long c, long from, long hi) {
        long lo = from, hiEx = hi + 1;
        while (lo < hiEx) {
            long mid = (lo + hiEx) >>> 1;
            if (value(dp, jNew, mid, c) <= value(dp, jOld, mid, c)) hiEx = mid;
            else lo = mid + 1;
        }
        return lo;
    }

    /** Быстрый ввод: любые целые, разделённые пробелами и переводами строк. */
    static final class FastScanner {
        private final InputStream in;
        private final byte[] buf = new byte[1 << 16];
        private int len = 0, ptr = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws IOException {
            if (ptr >= len) {
                len = in.read(buf, 0, buf.length);
                ptr = 0;
                if (len <= 0) return -1;
            }
            return buf[ptr++];
        }

        long nextLong() throws IOException {
            int ch = read();
            while (ch != -1 && ch <= ' ') ch = read();
            long sign = 1;
            if (ch == '-') {
                sign = -1;
                ch = read();
            }
            long val = 0;
            while (ch > ' ') {
                val = val * 10 + (ch - '0');
                ch = read();
            }
            return sign * val;
        }

        int nextInt() throws IOException {
            return (int) nextLong();
        }
    }

    // -----------------------------------------------------------------------
    // JUnit4: 10 наборов из tests/ (Input -> Output)
    // -----------------------------------------------------------------------

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes("UTF-8"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, "UTF-8"));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }

    @Test
    public void test01_sample() throws Exception {
        String input = """
                6 4 10 3
                5 7 4 6 3 2
                """;
        assertEquals("20", run(input));
    }

    @Test
    public void test02_minimum() throws Exception {
        String input = """
                1 1 7 0
                7
                """;
        assertEquals("1", run(input));
    }

    @Test
    public void test03_singleAtLimit() throws Exception {
        String input = """
                1 1 7 1000000000
                7
                """;
        assertEquals("1000000001", run(input));
    }

    @Test
    public void test04_noGrouping() throws Exception {
        String input = """
                2 1 1000 1000000000
                6 6
                """;
        assertEquals("2000000002", run(input));
    }

    @Test
    public void test05_groupingSavesHeader() throws Exception {
        String input = """
                2 2 1000 1000000000
                6 6
                """;
        assertEquals("1000000003", run(input));
    }

    @Test
    public void test06_64bitAnswer() throws Exception {
        String input = """
                5 1 100 1000000000
                1 1 1 1 1
                """;
        assertEquals("5000000005", run(input));
    }

    @Test
    public void test07_degenerateWindow() throws Exception {
        String input = """
                4 1 100 5
                3 7 2 6
                """;
        assertEquals("24", run(input));
    }

    @Test
    public void test08_duplicatesForcedPairing() throws Exception {
        String input = """
                4 2 4 3
                2 2 2 2
                """;
        assertEquals("12", run(input));
    }

    @Test
    public void test09_noSolution() throws Exception {
        String input = """
                3 1000000000 10 5
                4 11 3
                """;
        assertEquals("-1", run(input));
    }

    @Test
    public void test10_payloadBeforeSize() throws Exception {
        String input = """
                6 5 9 100
                5 4 2 3 2 2
                """;
        assertEquals("213", run(input));
    }
}