package by.bsuir.dsa.csv2026.gr510901.Чибисов;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {
    public static void main(String[] args) throws IOException {
        FastScanner in = new FastScanner();
        String first = in.next();
        if (first == null) {
            return;
        }
        int n = Integer.parseInt(first);
        int m = in.nextInt();

        long[] time = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            time[i] = in.nextLong();
        }

        List<List<Integer>> adj = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        int[] deps = new int[n + 1];
        for (int i = 0; i < m; i++) {
            int u = in.nextInt();
            int v = in.nextInt();
            adj.get(u).add(v);
            deps[v]++;
        }

        System.out.println(solve(n, time, adj, deps));
    }

    static long solve(int n, long[] time, List<List<Integer>> adj, int[] deps) {
        long[] endTime = new long[n + 1];
        Queue<Integer> queue = new ArrayDeque<>();

        for (int i = 1; i <= n; i++) {
            endTime[i] = time[i];
            if (deps[i] == 0) {
                queue.add(i);
            }
        }

        int processed = 0;
        long maxTime = 0;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            processed++;
            if (endTime[u] > maxTime) {
                maxTime = endTime[u];
            }

            for (int v : adj.get(u)) {
                if (endTime[u] + time[v] > endTime[v]) {
                    endTime[v] = endTime[u] + time[v];
                }
                deps[v]--;
                if (deps[v] == 0) {
                    queue.add(v);
                }
            }
        }

        if (processed < n) {
            return -1;
        }
        return maxTime;
    }

    static class FastScanner {
        private final BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer st;

        String next() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) {
                    return null;
                }
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }

    private static String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8.name()));
            main(new String[0]);
            return baos.toString(StandardCharsets.UTF_8.name()).trim().replace("\r\n", "\n");
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
    }

    @Test(timeout = 5000)
    public void test1() throws IOException {
        String input = """
                5 4
                10 20 50 15 40
                1 2
                1 3
                2 4
                3 4
                """;
        assertEquals("75", run(input));
    }

    @Test(timeout = 5000)
    public void test2() throws IOException {
        String input = """
                4 4
                10 20 30 40
                1 2
                2 3
                3 1
                2 4
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test3() throws IOException {
        String input = """
                1 0
                42
                """;
        assertEquals("42", run(input));
    }

    @Test(timeout = 5000)
    public void test4() throws IOException {
        String input = """
                1 1
                13
                1 1
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test5() throws IOException {
        String input = """
                5 0
                120 404 80 404 15
                """;
        assertEquals("404", run(input));
    }

    @Test(timeout = 5000)
    public void test6() throws IOException {
        String input = """
                4 3
                1000000000 1000000000 1000000000 1000000000
                1 2
                2 3
                3 4
                """;
        assertEquals("4000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test7() throws IOException {
        String input = """
                7 8
                5 10 3 8 2 100 20
                1 2
                1 2
                1 3
                2 4
                3 4
                3 5
                4 5
                6 7
                """;
        assertEquals("120", run(input));
    }

    @Test(timeout = 5000)
    public void test8() throws IOException {
        String input = """
                6 6
                10 20 30 5 5 5
                1 2
                2 3
                1 3
                4 5
                5 4
                5 6
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test9() throws IOException {
        String input = """
                10 10
                80 1000 200 100 50 50 50 50 50 37
                10 4
                4 5
                5 6
                6 7
                7 8
                8 9
                10 1
                1 3
                4 3
                3 2
                """;
        assertEquals("1337", run(input));
    }

    @Test(timeout = 5000)
    public void test10() throws IOException {
        StringBuilder sb = new StringBuilder("100 200\n");
        for (int i = 1; i <= 100; i++) sb.append(i % 3 == 0 ? 5 : 10).append(i < 100 ? ' ' : '\n');
        for (int k = 0; k <= 32; k++) {
            int a = 3 * k + 1, b = a + 1, c = a + 2, d = a + 3;
            sb.append(a).append(' ').append(b).append('\n')
              .append(a).append(' ').append(c).append('\n')
              .append(b).append(' ').append(d).append('\n')
              .append(c).append(' ').append(d).append('\n');
        }
        for (int k = 0; k <= 32; k++) sb.append(3 * k + 1).append(' ').append(3 * k + 4).append('\n');
        for (int k = 0; k <= 31; k++) sb.append(3 * k + 1).append(' ').append(3 * k + 7).append('\n');
        sb.append("1 100\n4 100\n7 100\n");
        assertEquals("670", run(sb.toString()));
    }
}