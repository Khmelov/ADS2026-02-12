package by.bsuir.dsa.csv2026.gr551002.Ефимчиков;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.util.StringTokenizer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        PrintWriter pw = new PrintWriter(System.out);

        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());
        long r = Long.parseLong(st.nextToken());

        long[] t = new long[n];
        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < n; i++) {
            t[i] = Long.parseLong(st.nextToken());
        }

        long lo = 1;
        long hi = n;
        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (feasible(mid, t, k, r)) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        pw.println(lo);
        pw.flush();
    }
 
    private static boolean feasible(long capacity, long[] t, int k, long r) {
        long tokens = capacity;
        long lastTime = t[0];
        int rejections = 0;

        for (int i = 0; i < t.length; i++) {
            long delta = t[i] - lastTime;
            lastTime = t[i];

            long added = r * delta;
            tokens = Math.min(capacity, tokens + added);

            if (tokens >= 1) {
                tokens--;
            } else {
                rejections++;
                if (rejections > k) {
                    return false;
                }
            }
        }
        return true;
    }


    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                5 0 1
                0 1 2 3 4
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                5 0 0
                0 1 2 3 4
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                5 2 0
                0 1 2 3 4
                """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                3 1 1
                0 0 5
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testSameTimestamps() throws Exception {
        String input = """
                3 0 1
                0 0 0
                """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testSingleRequestZeroR() throws Exception {
        String input = """
                1 0 0
                0
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testSingleRequestAllowOneReject() throws Exception {
        String input = """
                1 1 0
                0
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testStressBursts() throws Exception {
        String input = """
                100 0 1
                0 0 0 0 0 1 1 1 1 1 2 2 2 2 2 3 3 3 3 3 4 4 4 4 4 5 5 5 5 5 6 6 6 6 6 7 7 7 7 7 8 8 8 8 8 9 9 9 9 9 10 10 10 10 10 11 11 11 11 11 12 12 12 12 12 13 13 13 13 13 14 14 14 14 14 15 15 15 15 15 16 16 16 16 16 17 17 17 17 17 18 18 18 18 18 19 19 19 19 19
                """;
        assertEquals("81", run(input));
    }

    @Test(timeout = 5000)
    public void testStressAllInOneSecond() throws Exception {
        String input = """
                60 15 0
                0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
                """;
        assertEquals("45", run(input));
    }

    @Test(timeout = 5000)
    public void testStressTwoBigBursts() throws Exception {
        String input = """
                40 0 1000
                0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1 1
                """;
        assertEquals("20", run(input));
    }

    // ----------------- Вспомогательный метод для перехвата I/O -----------------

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