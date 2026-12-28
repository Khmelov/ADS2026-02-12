package by.bsuir.dsa.csv2026.gr551002.Терещенко;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Scanner;

public class Solution {

    private static final long INF = Long.MAX_VALUE / 4;

    public static long minServerCost(int tCount, int s0, long cHold, long cBoot, long cStop, int[] req) {
        int maxR = s0;
        for (int r : req) {
            if (r > maxR) {
                maxR = r;
            }
        }

        long[] prev = new long[maxR + 1];
        long[] curr = new long[maxR + 1];
        Arrays.fill(prev, INF);
        prev[s0] = 0;

        for (int t = 0; t < tCount; t++) {
            int rt = req[t];
            Arrays.fill(curr, INF);

            long bestUp = INF;
            for (int k = 0; k <= maxR; k++) {
                if (prev[k] < INF) {
                    bestUp = Math.min(bestUp, prev[k] - k * cBoot);
                }
                if (k >= rt && bestUp < INF) {
                    curr[k] = Math.min(curr[k], bestUp + k * (cBoot + cHold));
                }
            }

            long bestDown = INF;
            for (int k = maxR; k >= 0; k--) {
                if (prev[k] < INF) {
                    bestDown = Math.min(bestDown, prev[k] + k * cStop);
                }
                if (k >= rt && bestDown < INF) {
                    curr[k] = Math.min(curr[k], bestDown + k * (cHold - cStop));
                }
            }

            long[] temp = prev;
            prev = curr;
            curr = temp;
        }

        long ans = INF;
        for (long val : prev) {
            if (val < ans) {
                ans = val;
            }
        }
        return ans;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int t = sc.nextInt();
        int s0 = sc.nextInt();
        long cHold = sc.nextLong();
        long cBoot = sc.nextLong();
        long cStop = sc.nextLong();
        int[] req = new int[t];
        for (int i = 0; i < t; i++) {
            req[i] = sc.nextInt();
        }
        System.out.println(minServerCost(t, s0, cHold, cBoot, cStop, req));
    }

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

    @Test(timeout = 5000)
    public void testExamples() throws Exception {
        assertEquals("650", run("3 0\n10 100 50\n5 1 5\n"));
        assertEquals("900", run("5 10\n20 50 30\n10 1 1 4 8\n"));
        assertEquals("20", run("4 5\n1 100 100\n5 0 0 0\n"));
    }

    @Test(timeout = 5000)
    public void testEdgeCases() throws Exception {
        assertEquals("0", run("1 0\n1000000000 1000000000 1000000000\n0\n"));
        assertEquals("182", run("3 50\n5 100 1\n10 12 3\n"));
        assertEquals("590", run("6 0\n10 45 35\n2 6 3 6 1 6\n"));
        assertEquals("8000000000000", run("3 0\n1000000000 1000000000 1000000000\n2000 0 2000\n"));

        int[] twoValley = {10, 0, 0, 0, 0, 0, 0, 0, 0, 10, 0, 10};
        assertEquals(850L, minServerCost(twoValley.length, 0, 10, 15, 15, twoValley));

        int[] maxReq = new int[2000];
        for (int i = 0; i < 2000; i++) {
            maxReq[i] = (i % 2 == 0) ? 2000 : 0;
        }
        assertEquals(4_000_000_000_000_000L, minServerCost(2000, 2000, 1_000_000_000L, 1_000_000_000L, 1_000_000_000L, maxReq));
    }
}