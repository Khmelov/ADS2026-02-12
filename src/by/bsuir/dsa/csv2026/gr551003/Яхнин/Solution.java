package by.bsuir.dsa.csv2026.gr551003.Яхнин;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Solution {

    private static final long LIMIT = 1L << 31;

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner(System.in);
        if (!sc.hasNext()) {
            return;
        }
        int t = (int) sc.nextLong();
        StringBuilder out = new StringBuilder(t * 24);
        for (int i = 0; i < t; i++) {
            long x = sc.nextLong();
            long y = sc.nextLong();
            long[] ans = solve(x, y);
            out.append(ans[0]).append(' ').append(ans[1]).append('\n');
        }
        System.out.print(out);
        System.out.flush();
    }

    /**
     * Finds non-negative integers p and q with (p & q) == 0 minimizing |x - p| + |y - q|.
     * Always exists an optimal solution with either p == x or q == y.
     */
    static long[] solve(long x, long y) {
        if ((x & y) == 0L) {
            return new long[]{x, y};
        }
        long q = closestDisjoint(x, y);
        long p = closestDisjoint(y, x);
        if (Math.abs(y - q) <= Math.abs(x - p)) {
            return new long[]{x, q};
        }
        return new long[]{p, y};
    }

    /**
     * Returns a non-negative integer v minimizing |target - v| subject to (fixed & v) == 0.
     */
    private static long closestDisjoint(long fixed, long target) {
        long common = fixed & target;
        if (common == 0L) {
            return target;
        }
        int k = 63 - Long.numberOfLeadingZeros(common);

        // Largest value < target disjoint from fixed:
        // keep bits > k of target, clear bit k, fill bits < k wherever fixed has 0.
        long highMask = ~((1L << (k + 1)) - 1L);
        long lowMask = (1L << k) - 1L;
        long below = (target & highMask) | (lowMask & ~fixed);

        // Smallest value > target disjoint from fixed:
        // carry into the lowest bit j > k that is 0 in both fixed and target, clear bits < j.
        long used = fixed | target;
        int j = k + 1;
        while (((used >> j) & 1L) != 0L) {
            j++;
        }
        long above = (target & ~((1L << j) - 1L)) | (1L << j);

        return (target - below <= above - target) ? below : above;
    }

    private static final class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = new BufferedInputStream(in);
        }

        private int readByte() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }

        boolean hasNext() throws IOException {
            int c;
            while ((c = readByte()) != -1) {
                if (c > ' ') {
                    ptr--;
                    return true;
                }
            }
            return false;
        }

        long nextLong() throws IOException {
            int c = readByte();
            while (c != -1 && c <= ' ') {
                c = readByte();
            }
            if (c == -1) {
                throw new IOException("Unexpected end of input");
            }
            long sign = 1L;
            if (c == '-') {
                sign = -1L;
                c = readByte();
            }
            long val = 0L;
            while (c > ' ') {
                val = val * 10L + (c - '0');
                c = readByte();
            }
            return val * sign;
        }
    }

    @Test(timeout = 5000)
    public void testSampleCases() throws Exception {
        long[][] cases = {
                {0, 0}, {1, 1}, {3, 6}, {7, 11}, {4, 4}, {123, 321}
        };
        long[] expectedDist = {0, 1, 2, 3, 1, 5};
        StringBuilder sb = new StringBuilder();
        sb.append(cases.length).append('\n');
        for (long[] c : cases) {
            sb.append(c[0]).append(' ').append(c[1]).append('\n');
        }
        String[] lines = run(sb.toString()).split("\n");
        assertEquals(cases.length, lines.length);
        for (int i = 0; i < cases.length; i++) {
            assertValidAndOptimal(cases[i][0], cases[i][1], lines[i], expectedDist[i]);
        }
    }

    @Test(timeout = 5000)
    public void testSameBits() throws Exception {
        long[][] cases = {
                {7, 7},
                {4, 4},
                {1, 1},
                {15, 15},
                {1L << 29, 1L << 29},
                {(1L << 30) - 1, (1L << 30) - 1}
        };
        long[] expectedDist = {1, 1, 1, 1, 1, 1};
        StringBuilder sb = new StringBuilder();
        sb.append(cases.length).append('\n');
        for (long[] c : cases) {
            sb.append(c[0]).append(' ').append(c[1]).append('\n');
        }
        String[] lines = run(sb.toString()).split("\n");
        assertEquals(cases.length, lines.length);
        for (int i = 0; i < cases.length; i++) {
            assertValidAndOptimal(cases[i][0], cases[i][1], lines[i], expectedDist[i]);
        }
    }

    @Test(timeout = 5000)
    public void testExhaustiveSmall() {
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                long[] ans = solve(x, y);
                long p = ans[0];
                long q = ans[1];
                assertTrue("p must be non-negative", p >= 0);
                assertTrue("q must be non-negative", q >= 0);
                assertEquals("p & q must be 0 for " + x + "," + y, 0L, p & q);
                long dist = Math.abs(x - p) + Math.abs(y - q);
                assertEquals("optimal distance for " + x + "," + y, bruteMinDistance(x, y), dist);
            }
        }
    }

    @Test(timeout = 5000)
    public void testOptimalDistance() throws Exception {
        long[][] cases = {
                {0, 0}, {1, 0}, {0, 1}, {1, 1}, {3, 5}, {5, 6}, {6, 5},
                {7, 7}, {7, 11}, {9, 10}, {14, 13}, {15, 15}, {22, 13},
                {123, 321}, {123456, 654321}, {1L << 29, 1L << 29},
                {(1L << 30) - 1, (1L << 30) - 1},
                {(1L << 30) - 1, 1},
                {1, (1L << 30) - 1},
                {0x2AAAAAAA, 0x15555555},
                {0x2AAAAAAB, 0x15555555},
                {0x3FFFFFFE, 0x3FFFFFFE}
        };
        StringBuilder sb = new StringBuilder();
        sb.append(cases.length).append('\n');
        for (long[] c : cases) {
            sb.append(c[0]).append(' ').append(c[1]).append('\n');
        }
        String[] lines = run(sb.toString()).split("\n");
        assertEquals(cases.length, lines.length);
        for (int i = 0; i < cases.length; i++) {
            long expected = exactMinDistanceDp(cases[i][0], cases[i][1]);
            assertValidAndOptimal(cases[i][0], cases[i][1], lines[i], expected);
        }
    }

    @Test(timeout = 5000)
    public void testRandomCases() throws Exception {
        Random rnd = new Random(42);
        int count = 1000;
        long[] xs = new long[count];
        long[] ys = new long[count];
        StringBuilder sb = new StringBuilder();
        sb.append(count).append('\n');
        for (int i = 0; i < count; i++) {
            if (i % 4 == 0) {
                xs[i] = rnd.nextInt(1 << 30);
                ys[i] = rnd.nextInt(1 << 30);
            } else if (i % 4 == 1) {
                long mask = rnd.nextInt(1 << 30);
                xs[i] = mask;
                ys[i] = (((1L << 30) - 1L) ^ mask) | (1L << rnd.nextInt(30));
            } else if (i % 4 == 2) {
                xs[i] = rnd.nextInt(1 << 30) | rnd.nextInt(1 << 30);
                ys[i] = rnd.nextInt(1 << 30) | rnd.nextInt(1 << 30);
            } else {
                xs[i] = rnd.nextInt(1 << 12);
                ys[i] = rnd.nextInt(1 << 12);
            }
            sb.append(xs[i]).append(' ').append(ys[i]).append('\n');
        }
        String[] lines = run(sb.toString()).split("\n");
        assertEquals(count, lines.length);
        for (int i = 0; i < count; i++) {
            long expected = exactMinDistanceDp(xs[i], ys[i]);
            assertValidAndOptimal(xs[i], ys[i], lines[i], expected);
        }
    }

    @Test(timeout = 5000)
    public void testMaxConstraintsPerformance() throws Exception {
        Random rnd = new Random(2026);
        int t = 10_000;
        long[] xs = new long[t];
        long[] ys = new long[t];
        StringBuilder sb = new StringBuilder(t * 22);
        sb.append(t).append('\n');
        for (int i = 0; i < t; i++) {
            xs[i] = rnd.nextInt(1 << 30);
            ys[i] = rnd.nextInt(1 << 30);
            sb.append(xs[i]).append(' ').append(ys[i]).append('\n');
        }
        String[] lines = run(sb.toString()).split("\n");
        assertEquals(t, lines.length);
        for (int i = 0; i < t; i++) {
            String[] parts = lines[i].trim().split("\\s+");
            assertEquals(2, parts.length);
            long p = Long.parseLong(parts[0]);
            long q = Long.parseLong(parts[1]);
            assertTrue(p >= 0 && p < LIMIT);
            assertTrue(q >= 0 && q < LIMIT);
            assertEquals(0L, p & q);
        }
    }

    private static void assertValidAndOptimal(long x, long y, String line, long expectedDist) {
        String[] parts = line.trim().split("\\s+");
        assertEquals("Expected two numbers for " + x + "," + y, 2, parts.length);
        long p = Long.parseLong(parts[0]);
        long q = Long.parseLong(parts[1]);
        assertTrue("p out of bounds for " + x + "," + y + ": " + p, p >= 0 && p < LIMIT);
        assertTrue("q out of bounds for " + x + "," + y + ": " + q, q >= 0 && q < LIMIT);
        assertEquals("p & q must be 0 for " + x + "," + y, 0L, p & q);
        long dist = Math.abs(x - p) + Math.abs(y - q);
        assertEquals("distance for " + x + "," + y, expectedDist, dist);
    }

    private static long bruteMinDistance(int x, int y) {
        long best = Long.MAX_VALUE;
        for (int p = 0; p < 128; p++) {
            for (int q = 0; q < 128; q++) {
                if ((p & q) == 0) {
                    long d = Math.abs((long) x - p) + Math.abs((long) y - q);
                    if (d < best) {
                        best = d;
                    }
                }
            }
        }
        return best;
    }

    private static long exactMinDistanceDp(long x, long y) {
        final long INF = Long.MAX_VALUE / 4;
        long best = INF;
        int[] signs = {-1, 1};
        int[][] moves = {{0, 0}, {0, 1}, {1, 0}};
        for (int sp : signs) {
            for (int sq : signs) {
                long[][] dp = {{INF, INF}, {INF, 0L}};
                for (int b = 30; b >= 0; b--) {
                    int xb = (int) ((x >> b) & 1L);
                    int yb = (int) ((y >> b) & 1L);
                    long bit = 1L << b;
                    long[][] ndp = {{INF, INF}, {INF, INF}};
                    for (int tp = 0; tp <= 1; tp++) {
                        for (int tq = 0; tq <= 1; tq++) {
                            long cur = dp[tp][tq];
                            if (cur >= INF) {
                                continue;
                            }
                            for (int[] mv : moves) {
                                int bp = mv[0];
                                int bq = mv[1];
                                int ntp;
                                if (tp == 1) {
                                    if (sp == 1 && bp < xb) continue;
                                    if (sp == -1 && bp > xb) continue;
                                    ntp = (bp == xb) ? 1 : 0;
                                } else {
                                    ntp = 0;
                                }
                                int ntq;
                                if (tq == 1) {
                                    if (sq == 1 && bq < yb) continue;
                                    if (sq == -1 && bq > yb) continue;
                                    ntq = (bq == yb) ? 1 : 0;
                                } else {
                                    ntq = 0;
                                }
                                long nc = cur + (bp == 1 ? sp * bit : 0L) + (bq == 1 ? sq * bit : 0L);
                                if (nc < ndp[ntp][ntq]) {
                                    ndp[ntp][ntq] = nc;
                                }
                            }
                        }
                    }
                    dp = ndp;
                }
                long minRaw = Math.min(Math.min(dp[0][0], dp[0][1]), Math.min(dp[1][0], dp[1][1]));
                if (minRaw < INF) {
                    long realCost = minRaw - sp * x - sq * y;
                    if (realCost < best) {
                        best = realCost;
                    }
                }
            }
        }
        return best;
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
    }
}
