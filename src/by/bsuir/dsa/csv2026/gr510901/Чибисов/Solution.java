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

        int[] time = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            time[i] = in.nextInt();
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

    static int solve(int n, int[] time, List<List<Integer>> adj, int[] deps) {
        int[] endTime = new int[n + 1];
        Queue<Integer> queue = new ArrayDeque<>();

        for (int i = 1; i <= n; i++) {
            endTime[i] = time[i];
            if (deps[i] == 0) {
                queue.add(i);
            }
        }

        int processed = 0;
        int maxTime = 0;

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
    }

    private static String run(String input) throws IOException {
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8));
            main(new String[0]);
            return baos.toString(StandardCharsets.UTF_8).trim().replace("\r\n", "\n");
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
                1000000 1000000 1000000 1000000
                1 2
                2 3
                3 4
                """;
        assertEquals("4000000", run(input));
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
        int diamonds = 33_333;
        int n = 3 * diamonds + 1;
        int m = 2 * n;
        int pathNodes = 2 * diamonds + 1;

        int target = 10_000_000;
        int base = target / pathNodes;
        int rem = target % pathNodes;

        int[] p = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            p[i] = i;
        }
        java.util.Random rnd = new java.util.Random(42);
        for (int i = n; i > 1; i--) {
            int j = 1 + rnd.nextInt(i);
            int tmp = p[i];
            p[i] = p[j];
            p[j] = tmp;
        }

        int[] weights = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            weights[p[i]] = (i == 1) ? base + rem : (i % 3 == 0 ? base / 2 : base);
        }

        StringBuilder sb = new StringBuilder(m * 16);
        sb.append(n).append(' ').append(m).append('\n');
        for (int i = 1; i <= n; i++) {
            sb.append(weights[i]).append(i < n ? ' ' : '\n');
        }
        for (int k = 0; k < diamonds; k++) {
            int a = p[3 * k + 1], b = p[3 * k + 2], c = p[3 * k + 3], d = p[3 * k + 4];
            sb.append(a).append(' ').append(b).append('\n')
                    .append(a).append(' ').append(c).append('\n')
                    .append(b).append(' ').append(d).append('\n')
                    .append(c).append(' ').append(d).append('\n');
        }
        for (int k = 0; k < diamonds; k++) {
            sb.append(p[3 * k + 1]).append(' ').append(p[3 * k + 4]).append('\n');
        }
        for (int k = 0; k < diamonds - 1; k++) {
            sb.append(p[3 * k + 1]).append(' ').append(p[3 * k + 7]).append('\n');
        }
        sb.append(p[1]).append(' ').append(p[n]).append('\n')
                .append(p[4]).append(' ').append(p[n]).append('\n')
                .append(p[7]).append(' ').append(p[n]).append('\n');

        String input = sb.toString();

        assertEquals(String.valueOf(target), run(input));
    }
}