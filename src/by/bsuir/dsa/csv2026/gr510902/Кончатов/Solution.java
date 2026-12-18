package by.bsuir.dsa.csv2026.gr510902.Кончатов;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.StreamTokenizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {

    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new BufferedInputStream(System.in));
        in.nextToken();
        int n = (int) in.nval;

        long[] tasks = new long[n];
        int[] ends = new int[n];
        for (int i = 0; i < n; i++) {
            in.nextToken();
            long s = (long) in.nval;
            in.nextToken();
            long e = (long) in.nval;
            tasks[i] = (s << 32) | e;
            ends[i] = (int) e;
        }
        Arrays.sort(tasks);
        Arrays.sort(ends);
        long disjoint = 0;
        for (long task : tasks) {
            disjoint += upperBound(ends, (int) (task >>> 32));
        }
        long conflicts = (long) n * (n - 1) / 2 - disjoint;
        long blocks = 0;
        long busy = 0;
        long left = tasks[0] >>> 32;
        long right = tasks[0] & 0xFFFFFFFFL;
        for (int i = 1; i < n; i++) {
            long s = tasks[i] >>> 32;
            long e = tasks[i] & 0xFFFFFFFFL;
            if (s <= right) {
                right = Math.max(right, e);
            } else {
                blocks++;
                busy += right - left;
                left = s;
                right = e;
            }
        }
        blocks++;
        busy += right - left;

        System.out.println(conflicts);
        System.out.println(blocks);
        System.out.println(busy);
    }

    static int upperBound(int[] a, int x) {
        int lo = 0, hi = a.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] <= x) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                6
                0 10
                10 20
                15 25
                30 40
                35 36
                50 60
                """;

        assertEquals("""
2
3
45""", run(input));
    }

    @Test(timeout = 5000)
    public void testSingleTask() throws Exception {
        String input = """
                1
                5 8
                """;

        assertEquals("""
0
1
3""", run(input));
    }
    @Test(timeout = 5000)
    public void testOnlyTouching() throws Exception {
        String input = """
                3
                0 5
                5 10
                10 15
                """;

        assertEquals("""
0
1
15""", run(input));
    }

    @Test(timeout = 5000)
    public void testNestedIntervals() throws Exception {
        String input = """
                5
                0 100
                10 20
                30 40
                50 60
                5 95
                """;

        assertEquals("""
7
1
100""", run(input));
    }
    @Test(timeout = 5000)
    public void testIdenticalIntervals() throws Exception {
        String input = """
                5
                3 8
                3 8
                3 8
                3 8
                3 8
                """;

        assertEquals("""
10
1
5""", run(input));
    }
    @Test(timeout = 5000)
    public void testGaps() throws Exception {
        String input = """
                4
                0 1
                2 3
                4 5
                6 7
                """;

        assertEquals("""
0
4
4""", run(input));
    }
    @Test(timeout = 5000)
    public void testReverseOrder() throws Exception {
        String input = """
                4
                30 40
                20 35
                10 25
                0 15
                """;

        assertEquals("""
3
1
40""", run(input));
    }
    @Test(timeout = 5000)
    public void testFixedIntervals() throws Exception {
        String input = """
            4
            0 10
            5 15
            20 30
            25 35
            """;
        assertEquals("""
                2
                2
                30""", run(input));
    }

    @Test(timeout = 5000)
    public void testTwoOverlappingIntervals() throws Exception {
        String input = """
                2
                0 1000000000
                0 1000000000
            """;
        assertEquals("""
            1
            1
            1000000000""", run(input));
    }

    @Test(timeout = 5000)
    public void testTwoBlocksShuffled() throws Exception {
        String input = """
                4
                10000 16000
                0 6000
                15000 19000
                5000 9000
            """;
        assertEquals("""
            2
            2
            18000""", run(input));
    }
    private static String bruteForce(int[] s, int[] e) {
        int n = s.length;
        long conflicts = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (Math.max(s[i], s[j]) < Math.min(e[i], e[j])) {
                    conflicts++;
                }
            }
        }

        Integer[] order = new Integer[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        Arrays.sort(order, (x, y) -> Integer.compare(s[x], s[y]));

        long blocks = 0;
        long busy = 0;
        long left = s[order[0]];
        long right = e[order[0]];
        for (int k = 1; k < n; k++) {
            int i = order[k];
            if (s[i] <= right) {
                right = Math.max(right, e[i]);
            } else {
                blocks++;
                busy += right - left;
                left = s[i];
                right = e[i];
            }
        }
        blocks++;
        busy += right - left;

        return conflicts + "\n" + blocks + "\n" + busy;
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