package by.bsuir.dsa.csv2026.gr510901.Качур;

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

    private static boolean canTransfer(long[] a, int k, long limit) {
        if (limit < 0) {
            return false;
        }
        int n = a.length;
        if (n == 0) {
            return k >= 0;
        }
        if (k <= 0) {
            return false;
        }

        int windows = 1;
        long currentSum = 0L;

        for (long size : a) {
            if (size > limit) {
                return false;
            }
            if (currentSum + size <= limit) {
                currentSum += size;
            } else {
                windows++;
                if (windows > k) {
                    return false;
                }
                currentSum = size;
            }
        }
        return true;
    }

    public static long solve(int n, int k, long[] a) {
        if (n == 0) {
            return 0L;
        }
        if (k <= 0) {
            return -1L;
        }

        long totalSum = 0L;
        for (long size : a) {
            totalSum += size;
        }

        if (!canTransfer(a, k, totalSum)) {
            return -1L;
        }

        long low = -1L;
        long high = totalSum;

        while (low + 1 < high) {
            long mid = low + (high - low) / 2;
            if (canTransfer(a, k, mid)) {
                high = mid;
            } else {
                low = mid;
            }
        }

        return high;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        StringTokenizer[] stHolder = new StringTokenizer[1];

        int n = nextInt(br, stHolder);
        if (n == -1) {
            return;
        }
        int k = nextInt(br, stHolder);

        long[] a = new long[n];
        for (int i = 0; i < n; i++) {
            a[i] = nextLong(br, stHolder);
        }

        System.out.println(solve(n, k, a));
    }

    private static String nextToken(BufferedReader br, StringTokenizer[] stHolder) throws IOException {
        while (stHolder[0] == null || !stHolder[0].hasMoreTokens()) {
            String line = br.readLine();
            if (line == null) {
                return null;
            }
            stHolder[0] = new StringTokenizer(line);
        }
        return stHolder[0].nextToken();
    }

    private static int nextInt(BufferedReader br, StringTokenizer[] stHolder) throws IOException {
        String tok = nextToken(br, stHolder);
        return tok == null ? -1 : Integer.parseInt(tok);
    }

    private static long nextLong(BufferedReader br, StringTokenizer[] stHolder) throws IOException {
        String tok = nextToken(br, stHolder);
        return tok == null ? 0L : Long.parseLong(tok);
    }

    private static String run(String input) throws Exception {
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

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        assertEquals("50", run("5 3 10 40 20 30 50"));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        assertEquals("0", run("0 5"));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        assertEquals("-1", run("3 0 1 2 3"));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        assertEquals("1000", run("4 1 100 200 300 400"));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        assertEquals("15", run("4 10 7 2 15 9"));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        assertEquals("0", run("6 2 0 0 0 0 0 0"));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        assertEquals("42", run("1 1 42"));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        assertEquals("50", run("6 3 25 25 25 25 25 25"));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        assertEquals("2000000000", run("4 2 1000000000 1000000000 1000000000 1000000000"));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        assertEquals(
                "5000000000",
                run("25 5 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000 1000000000")
        );
    }
}