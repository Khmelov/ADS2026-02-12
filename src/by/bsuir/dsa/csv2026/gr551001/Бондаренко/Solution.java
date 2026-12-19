package by.bsuir.dsa.csv2026.gr551001.Бондаренко;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Solution {

    static class Job implements Comparable<Job> {
        final long r;
        final long d;

        Job(long r, long d) {
            this.r = r;
            this.d = d;
        }

        @Override
        public int compareTo(Job other) {
            if (this.r != other.r) {
                return Long.compare(this.r, other.r);
            }
            return Long.compare(this.d, other.d);
        }
    }

    private static boolean canSchedule(int k, int n, long[] r, long[] d) {
        PriorityQueue<Long> minHeap = new PriorityQueue<>();
        int idx = 0;
        long currentTime = 0;

        while (idx < n || !minHeap.isEmpty()) {
            if (minHeap.isEmpty() && idx < n && currentTime < r[idx]) {
                currentTime = r[idx];
            }

            while (idx < n && r[idx] <= currentTime) {
                minHeap.offer(d[idx]);
                idx++;
            }

            int workersUsed = 0;
            while (workersUsed < k && !minHeap.isEmpty()) {
                long earliestDeadline = minHeap.poll();
                if (earliestDeadline <= currentTime) {
                    return false;
                }
                workersUsed++;
            }

            currentTime++;
        }

        return true;
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line = br.readLine();
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        int n = Integer.parseInt(line.trim());
        Job[] jobs = new Job[n];
        boolean impossible = false;

        StringTokenizer st = null;
        for (int i = 0; i < n; i++) {
            while (st == null || !st.hasMoreTokens()) {
                String nextLine = br.readLine();
                if (nextLine == null) {
                    break;
                }
                st = new StringTokenizer(nextLine);
            }
            long r = Long.parseLong(st.nextToken());
            long d = Long.parseLong(st.nextToken());

            if (r >= d) {
                impossible = true;
            }
            jobs[i] = new Job(r, d);
        }

        if (impossible) {
            System.out.println(-1);
            return;
        }

        Arrays.sort(jobs);

        long[] rArr = new long[n];
        long[] dArr = new long[n];
        for (int i = 0; i < n; i++) {
            rArr[i] = jobs[i].r;
            dArr[i] = jobs[i].d;
        }

        int low = 1;
        int high = n;
        int ans = n;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (canSchedule(mid, n, rArr, dArr)) {
                ans = mid;
                high = mid - 1;
            } else {
                low = mid + 1;
            }
        }

        System.out.println(ans);
    }

    // ==================== JUnit4 Tests ====================

    @Test(timeout = 5000)
    public void test1() throws Exception {
        String input = """
                4
                0 2
                0 2
                1 2
                1 3
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws Exception {
        String input = """
                3
                1 4
                2 4
                3 4
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws Exception {
        String input = """
                2
                5 5
                0 10
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws Exception {
        String input = """
                1
                0 1
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws Exception {
        String input = """
                3
                0 5
                4 2
                1 6
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws Exception {
        String input = """
                5
                10 11
                10 11
                10 11
                10 11
                10 11
                """;
        assertEquals("5", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws Exception {
        String input = """
                4
                0 10
                0 10
                2 3
                2 3
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws Exception {
        String input = """
                4
                0 2
                100000000 100000002
                999999998 1000000000
                999999999 1000000000
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws Exception {
        String input = """
                6
                0 3
                0 3
                1 3
                1 4
                2 4
                2 4
                """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws Exception {
        String input = """
                10
                5 7
                0 5
                5 6
                1 5
                5 6
                2 5
                5 7
                3 5
                5 6
                4 5
                """;
        assertEquals("3", run(input));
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