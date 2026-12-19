package by.bsuir.dsa.csv2026.gr551004.Савицкий;

import org.junit.Test;

import java.io.*;
import java.util.*;

import static org.junit.Assert.assertEquals;

public class Solution {
    private static final long INF = Long.MAX_VALUE / 4;

    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new BufferedInputStream(System.in));
        int n = nextInt(in), m = nextInt(in), k = nextInt(in), e = nextInt(in), s = nextInt(in);

        int[] head = new int[n + 1];
        Arrays.fill(head, -1);
        int[] next = new int[2 * m];
        int[] to = new int[2 * m];
        long[] walk = new long[2 * m];
        long[] fire = new long[2 * m];
        int cnt = 0;
        for (int i = 0; i < m; i++) {
            int u = nextInt(in), v = nextInt(in);
            long w = nextInt(in), g = nextInt(in);
            to[cnt] = v; walk[cnt] = w; fire[cnt] = g; next[cnt] = head[u]; head[u] = cnt++;
            to[cnt] = u; walk[cnt] = w; fire[cnt] = g; next[cnt] = head[v]; head[v] = cnt++;
        }

        long[] f = new long[n + 1];
        Arrays.fill(f, INF);
        PriorityQueue<long[]> q = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        for (int i = 0; i < k; i++) {
            int x = nextInt(in);
            f[x] = 0;
            q.add(new long[]{0, x});
        }
        while (!q.isEmpty()) {
            long[] cur = q.poll();
            int v = (int) cur[1];
            if (cur[0] != f[v]) continue;
            for (int i = head[v]; i >= 0; i = next[i]) {
                if (fire[i] < 0) continue;
                long d = f[v] + fire[i];
                if (d < f[to[i]]) {
                    f[to[i]] = d;
                    q.add(new long[]{d, to[i]});
                }
            }
        }

        long[] last = new long[n + 1];
        Arrays.fill(last, -1);
        PriorityQueue<long[]> p = new PriorityQueue<>((a, b) -> Long.compare(b[0], a[0]));
        for (int i = 0; i < e; i++) {
            int x = nextInt(in);
            last[x] = limit(f[x]);
            if (last[x] >= 0) p.add(new long[]{last[x], x});
        }
        while (!p.isEmpty()) {
            long[] cur = p.poll();
            int v = (int) cur[1];
            if (cur[0] != last[v]) continue;
            for (int i = head[v]; i >= 0; i = next[i]) {
                int u = to[i];
                long leave = last[v] == INF ? INF : last[v] - walk[i];
                long c = Math.min(limit(f[u]), leave);
                if (c > last[u]) {
                    last[u] = c;
                    p.add(new long[]{c, u});
                }
            }
        }

        System.out.println(last[s] == INF ? "SAFE" : String.valueOf(last[s]));
    }

    private static long limit(long fireTime) {
        return fireTime == INF ? INF : fireTime - 1;
    }

    private static int nextInt(StreamTokenizer in) throws IOException {
        in.nextToken();
        return (int) in.nval;
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                5 5 1 1 1
                1 2 2 5
                2 3 2 5
                3 5 2 -1
                2 4 3 6
                1 5 20 -1
                4
                5
                """;

        assertEquals("10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 2 1 1 1
                1 2 4 3
                2 3 5 -1
                3
                2
                """;

        assertEquals("SAFE", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                3 2 1 1 2
                1 2 1 1
                2 3 10 -1
                1
                3
                """;

        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                3 2 1 1 1
                1 2 5 -1
                2 3 5 -1
                1
                3
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                3 2 1 1 1
                1 2 5 -1
                2 3 2 5
                3
                2
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                4 3 1 1 4
                1 2 3 7
                2 3 1 8
                3 4 1 5
                1
                4
                """;

        assertEquals("19", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                6 7 2 2 1
                1 2 3 10
                2 3 4 10
                1 4 5 20
                4 5 5 20
                2 6 2 4
                5 3 1 -1
                6 4 2 30
                6 3
                5 3
                """;

        assertEquals("13", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                5 4 1 1 1
                1 2 1 1000000000
                2 3 1 1000000000
                3 4 1 1000000000
                1 5 1 -1
                4
                5
                """;

        assertEquals("2999999999", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                4 2 1 1 1
                1 2 3 4
                3 4 2 2
                2
                4
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                7 8 1 2 1
                1 2 4 9
                2 3 4 9
                3 7 4 9
                1 4 6 15
                4 5 6 15
                5 7 3 -1
                6 2 1 3
                6 3 2 -1
                6
                7 5
                """;

        assertEquals("11", run(input));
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