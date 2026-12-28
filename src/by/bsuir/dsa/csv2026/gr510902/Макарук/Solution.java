package by.bsuir.dsa.csv2026.gr510902.Макарук;

import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt(), k = in.nextInt();
        long h = in.nextLong(), lo = 0, hi = h;
        long[] s = new long[n];
        for (int i = 0; i < n; i++) {
            s[i] = in.nextLong();
            lo = Math.max(lo, h + s[i]);
            hi += s[i];
        }
        while (lo < hi) {
            long mid = (lo + hi) / 2, cur = h;
            int b = 1;
            for (long x : s) {
                if (cur + x > mid) { b++; cur = h; }
                cur += x;
            }
            if (b <= k) hi = mid; else lo = mid + 1;
        }
        System.out.println(lo);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                5 2 10
                7 2 5 10 8
                """;

        assertEquals("28", run(input));
    }

    @Test(timeout = 5000)
    public void testSingleRecord() throws Exception {
        String input = """
                1 1 0
                1
                """;

        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testOneBatch() throws Exception {
        String input = """
                6 1 5
                3 1 4 1 5 9
                """;

        assertEquals("28", run(input));
    }

    @Test(timeout = 5000)
    public void testEveryRecordAlone() throws Exception {
        String input = """
                6 6 5
                3 1 4 1 5 9
                """;

        assertEquals("14", run(input));
    }

    @Test(timeout = 5000)
    public void testZeroHeader() throws Exception {
        String input = """
                8 3 0
                5 5 5 5 5 5 5 5
                """;

        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void testHugeHeader() throws Exception {
        String input = """
                10 4 1000000000
                21 10 26 42 4 5 35 7 24 38
                """;

        assertEquals("1000000062", run(input));
    }

    @Test(timeout = 5000)
    public void testHugeLastRecord() throws Exception {
        String input = """
                12 3 7
                1 1 1 1 1 1 1 1 1 1 1 100
                """;

        assertEquals("107", run(input));
    }

    @Test(timeout = 5000)
    public void testMaxValuesOverflow() throws Exception {
        String input = "300 1 1000000000\n" + String.join(" ", Collections.nCopies(300, "1000000000"));

        assertEquals("301000000000", run(input));
    }

    @Test(timeout = 5000)
    public void testLargeRandom() throws Exception {
        assertEquals("5126741912", run(gen(300, 30, 12345, 1000000000, 9)));
    }

    @Test(timeout = 5000)
    public void testManyBatches() throws Exception {
        assertEquals("161", run(gen(1000, 400, 1, 100, 10)));
    }

    static String gen(int n, int k, long h, int max, int seed) {
        Random r = new Random(seed);
        StringBuilder sb = new StringBuilder(n + " " + k + " " + h + "\n");
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(1 + r.nextInt(max));
        return sb.toString();
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out));

        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }

        return out.toString().trim().replace("\r\n", "\n");
    }
}