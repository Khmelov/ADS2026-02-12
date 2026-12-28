package by.bsuir.dsa.csv2026.gr510901.Пецевич;

import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

import static org.junit.Assert.assertEquals;

public class Solution {

    private record Edge(int to, int phase) {}

    private record State(long time, int vertex, int rem) {}

    private static final class FastScanner {
        private final BufferedInputStream in = new BufferedInputStream(System.in);
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        private int readByte() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }

        long nextLong() throws IOException {
            int c;
            do {
                c = readByte();
            } while (c <= ' ' && c != -1);

            if (c == -1) {
                return Long.MIN_VALUE;
            }

            long sign = 1L;
            if (c == '-') {
                sign = -1L;
                c = readByte();
            }

            long val = 0L;
            while (c > ' ') {
                val = val * 10L + (c - '0');
                c = readByte();
            }
            return val * sign;
        }
    }

    private static long nextArrival(long avail, int phase, int period) {
        long rem = avail % period;
        long diff = (phase - rem + period) % period;
        long sendTime = avail + diff;
        return sendTime + 1L;
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner();
        long nLong = scanner.nextLong();
        if (nLong == Long.MIN_VALUE) {
            return;
        }

        int n = (int) nLong;
        int m = (int) scanner.nextLong();
        int k = (int) scanner.nextLong();
        int src = (int) scanner.nextLong();
        int dst = (int) scanner.nextLong();

        List<List<Edge>> adj = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = (int) scanner.nextLong();
            int v = (int) scanner.nextLong();
            int r = (int) scanner.nextLong();
            adj.get(u).add(new Edge(v, r));
        }

        long inf = Long.MAX_VALUE / 4L;
        long[][] dist = new long[n + 1][k];
        for (int i = 0; i <= n; i++) {
            Arrays.fill(dist[i], inf);
        }

        PriorityQueue<State> pq = new PriorityQueue<>(Comparator.comparingLong(State::time));
        dist[src][0] = 0L;
        pq.add(new State(0L, src, 0));

        long bestDst = inf;
        boolean firstStepFromSrc = true;

        while (!pq.isEmpty()) {
            State cur = pq.poll();
            long curT = cur.time();
            int u = cur.vertex();
            int rem = cur.rem();

            if (curT != dist[u][rem]) {
                continue;
            }
            if (curT >= bestDst && !(u == src && firstStepFromSrc)) {
                continue;
            }

            for (Edge edge : adj.get(u)) {
                long arrT = nextArrival(curT, edge.phase(), k);
                int vRem = (int) (arrT % k);
                int v = edge.to();
                if (arrT < dist[v][vRem]) {
                    dist[v][vRem] = arrT;
                    if (v == dst && arrT < bestDst) {
                        bestDst = arrT;
                    }
                    pq.add(new State(arrT, v, vRem));
                }
            }

            if (u == src) {
                firstStepFromSrc = false;
            }
        }

        System.out.println(bestDst == inf ? -1L : bestDst);
    }

    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                3 2 4 1 3
                1 2 2
                2 3 1
                """;
        assertEquals("6", run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() throws Exception {
        String input = """
                2 1 5 1 2
                1 2 0
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() throws Exception {
        String input = """
                2 1 5 1 2
                1 2 3
                """;
        assertEquals("4", run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() throws Exception {
        String input = """
                3 0 10 1 3
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() throws Exception {
        String input = """
                2 2 1 1 2
                1 2 0
                1 2 0
                """;
        assertEquals("1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() throws Exception {
        String input = """
                3 2 4 1 1
                1 2 0
                2 1 1
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() throws Exception {
        String input = """
                3 3 3 1 3
                1 2 0
                2 3 0
                1 3 2
                """;
        assertEquals("3", run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() throws Exception {
        String input = """
                4 3 6 1 4
                1 2 1
                2 3 1
                3 4 1
                """;
        assertEquals("14", run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() throws Exception {
        String input = """
                3 2 20 1 3
                1 2 19
                2 3 18
                """;
        assertEquals("39", run(input));
    }

    @Test(timeout = 5000)
    public void testCase10() throws Exception {
        String input = """
                4 3 4 1 4
                1 2 0
                1 3 1
                3 4 0
                """;
        assertEquals("5", run(input));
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