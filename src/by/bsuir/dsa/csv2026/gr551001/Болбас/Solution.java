package by.bsuir.dsa.csv2026.gr551001.Болбас;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws Exception {
        FastScanner in = new FastScanner(System.in);
        if (!in.hasNext()) {
            return;
        }
        int n = in.nextInt();
        long cUp = in.nextLong();
        long cRun = in.nextLong();
        long cDown = in.nextLong();

        long[] d = new long[n];
        for (int i = 0; i < n; i++) {
            d[i] = in.nextLong();
        }

        System.out.println(solve(n, cUp, cRun, cDown, d));
    }

    /**
     * Computes minimum autoscaling cost in O(N) time and O(N) space
     * via horizontal layer decomposition and a monotonic decreasing stack.
     */
    static long solve(int n, long cUp, long cRun, long cDown, long[] d) {
        long switchCost = cUp + cDown;

        // Baseline: x_i = d_i. Since x_0 = x_{N+1} = 0, total startups equal total shutdowns,
        // so every upward step pays (cUp + cDown) in total transition cost.
        long baseline = 0;
        long prev = 0;
        for (int i = 0; i < n; i++) {
            long val = d[i];
            baseline += cRun * val;
            if (val > prev) {
                baseline += switchCost * (val - prev);
            }
            prev = val;
        }

        // Stack invariant: indices have strictly decreasing d[] (open left walls).
        int[] stack = new int[n];
        int top = 0;
        long savings = 0;

        for (int r = 0; r < n; r++) {
            long rightHeight = d[r];
            while (top > 0 && d[stack[top - 1]] <= rightHeight) {
                int mid = stack[--top];
                if (top > 0) {
                    int l = stack[top - 1];
                    long dh = Math.min(d[l], rightHeight) - d[mid];
                    long gap = r - l - 1L;
                    long bridgeCost = gap * cRun;
                    if (dh > 0 && bridgeCost < switchCost) {
                        savings += dh * (switchCost - bridgeCost);
                    }
                }
            }
            stack[top++] = r;
        }

        return baseline - savings;
    }

    private static final class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;

        FastScanner(InputStream stream) {
            this.br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }

        boolean hasNext() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) {
                    return false;
                }
                st = new StringTokenizer(line);
            }
            return true;
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }

        private String next() throws IOException {
            if (!hasNext()) {
                throw new IOException("Unexpected end of input");
            }
            return st.nextToken();
        }
    }

    @Test(timeout = 5000)
    public void testCase01() throws Exception {
        assertEquals("92", run("7 5 2 3\n4 1 1 4 2 5 1\n"));
    }

    @Test(timeout = 5000)
    public void testCase02() throws Exception {
        assertEquals("0", run("1 10 5 10\n0\n"));
    }

    @Test(timeout = 5000)
    public void testCase03() throws Exception {
        assertEquals("128", run("5 10 3 7\n4 4 4 4 4\n"));
    }

    @Test(timeout = 5000)
    public void testCase04() throws Exception {
        assertEquals("100", run("4 2 2 1\n10 0 0 10\n"));
    }

    @Test(timeout = 5000)
    public void testCase05() throws Exception {
        assertEquals("296", run("9 7 2 5\n10 5 5 1 5 8 2 2 10\n"));
    }

    @Test(timeout = 5000)
    public void testCase06() throws Exception {
        assertEquals("90", run("6 6 2 0\n5 0 0 0 5 5\n"));
    }

    @Test(timeout = 5000)
    public void testCase07() throws Exception {
        assertEquals("70000000000000", run("5 10000 10000 10000\n1000000000 0 1000000000 0 1000000000\n"));
    }

    @Test(timeout = 5000)
    public void testCase08() throws Exception {
        assertEquals("300", run("5 10 0 20\n0 10 2 10 0\n"));
    }

    @Test(timeout = 5000)
    public void testCase09() throws Exception {
        assertEquals("69894554728000", run(
                "60 10000 1000 10000\n"
                + "103527589 207042833 310558077 414073321 517588565 621103809 724619053 828134297 931649541 35164784 "
                + "138680028 242195272 345710516 449225760 552741004 656256248 759771492 863286736 966801980 70317223 "
                + "173832467 277347711 380862955 484378199 587893443 691408687 794923931 898439175 1954418 105469662 "
                + "208984906 312500150 416015394 519530638 623045882 726561126 830076370 933591614 37106857 140622101 "
                + "244137345 347652589 451167833 554683077 658198321 761713565 865228809 968744053 72259296 175774540 "
                + "279289784 382805028 486320272 589835516 693350760 796866004 900381248 3896491 107411735 210926979\n"
        ));
    }

    @Test(timeout = 5000)
    public void testCase10() throws Exception {
        assertEquals("1010000000000000", run(
                "100 10000 10000 10000\n"
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0 "
                + "1000000000 0 1000000000 0 1000000000 0 1000000000 0 1000000000 0\n"
        ));
    }

    private String run(String input) throws Exception {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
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