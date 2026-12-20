package by.bsuir.dsa.csv2026.gr551001.Богуш;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    // Можно ли разбить слои не более чем на k стадий,
    // чтобы время каждой стадии было <= limitTime, а память <= memLimit
    static boolean canSplit(long limitTime, int k, long memLimit, long[] t, long[] m) {
        int stages = 1;
        long curTime = 0;
        long curMem = 0;

        for (int i = 0; i < t.length; i++) {
            if (t[i] > limitTime || m[i] > memLimit) {
                return false;
            }
            if (curTime + t[i] > limitTime || curMem + m[i] > memLimit) {
                stages++;
                curTime = 0;
                curMem = 0;
            }
            curTime += t[i];
            curMem += m[i];
        }
        return stages <= k;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        int n = Integer.parseInt(st.nextToken());
        int k = Integer.parseInt(st.nextToken());
        long memLimit = Long.parseLong(st.nextToken());

        long[] t = new long[n];
        long[] m = new long[n];

        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < n; i++) {
            t[i] = Long.parseLong(st.nextToken());
        }
        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < n; i++) {
            m[i] = Long.parseLong(st.nextToken());
        }

        long lo = 0;
        long hi = 0;
        for (int i = 0; i < n; i++) {
            lo = Math.max(lo, t[i]);
            hi += t[i];
        }

        if (!canSplit(hi, k, memLimit, t, m)) {
            System.out.println(-1);
            return;
        }

        while (lo < hi) {
            long mid = lo + (hi - lo) / 2;
            if (canSplit(mid, k, memLimit, t, m)) {
                hi = mid;
            } else {
                lo = mid + 1;
            }
        }
        System.out.println(lo);
    }

    // ---------- Тесты ----------

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                6 3 6
                4 2 7 3 5 1
                3 2 4 2 3 1
                """;

        assertEquals("9", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                1 1 5
                7
                5
                """;

        assertEquals("7", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                5 1 100
                3 8 1 9 2
                10 20 5 30 15
                """;

        assertEquals("23", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                7 7 1000
                5 12 3 12 7 1 9
                100 200 150 50 300 80 120
                """;

        assertEquals("12", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                4 3 10
                2 3 4 5
                4 11 3 2
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                6 2 10
                1 1 1 1 1 1
                6 6 6 6 6 6
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                8 4 10
                10 1 1 1 1 1 1 10
                5 5 5 5 5 5 5 5
                """;

        assertEquals("11", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                6 3 100
                5 5 5 5 5 5
                7 7 7 7 7 7
                """;

        assertEquals("10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                5 3 10
                2 3 20 4 1
                1 2 3 2 1
                """;

        assertEquals("20", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                4 2 10
                1 2 3 4
                5 5 5 5
                """;

        assertEquals("7", run(input));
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