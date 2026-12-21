package by.bsuir.dsa.csv2026.gr551001.Киринская;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.*;
import java.util.*;

public class Solution {

    static class Edge {
        int to;
        long weight;

        Edge(int to, long weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    static class State implements Comparable<State> {
        int node;
        int usedBoosts;
        long dist;

        State(int node, int usedBoosts, long dist) {
            this.node = node;
            this.usedBoosts = usedBoosts;
            this.dist = dist;
        }

        @Override
        public int compareTo(State other) {
            return Long.compare(this.dist, other.dist);
        }
    }

    public static void main(String[] args) throws Exception {
        FastScanner scanner = new FastScanner(System.in);
        String firstToken = scanner.next();
        if (firstToken == null) {
            return;
        }

        int n = Integer.parseInt(firstToken);
        int m = scanner.nextInt();
        int k = scanner.nextInt();

        List<List<Edge>> graph = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            graph.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt();
            int v = scanner.nextInt();
            long w = scanner.nextLong();
            graph.get(u).add(new Edge(v, w));
            graph.get(v).add(new Edge(u, w));
        }

        long[][] dist = new long[n + 1][k + 1];
        long INF = Long.MAX_VALUE / 4;
        for (int i = 1; i <= n; i++) {
            Arrays.fill(dist[i], INF);
        }

        dist[1][0] = 0;
        PriorityQueue<State> pq = new PriorityQueue<>();
        pq.add(new State(1, 0, 0));

        while (!pq.isEmpty()) {
            State current = pq.poll();
            int u = current.node;
            int used = current.usedBoosts;
            long d = current.dist;

            if (d > dist[u][used]) {
                continue;
            }

            for (Edge edge : graph.get(u)) {
                int v = edge.to;
                long w = edge.weight;

                // Перелет без использования модуля форсажа
                if (dist[u][used] + w < dist[v][used]) {
                    dist[v][used] = dist[u][used] + w;
                    pq.add(new State(v, used, dist[v][used]));
                }

                // Перелет с использованием модуля форсажа (затраты энергии = 0)
                if (used < k && dist[u][used] < dist[v][used + 1]) {
                    dist[v][used + 1] = dist[u][used];
                    pq.add(new State(v, used + 1, dist[v][used + 1]));
                }
            }
        }

        long ans = INF;
        for (int j = 0; j <= k; j++) {
            ans = Math.min(ans, dist[n][j]);
        }

        System.out.println(ans == INF ? -1 : ans);
    }

    static class FastScanner {
        private final InputStream in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0;
        private int len = 0;

        FastScanner(InputStream in) {
            this.in = in;
        }

        private int read() throws IOException {
            if (ptr >= len) {
                len = in.read(buffer);
                ptr = 0;
                if (len <= 0) {
                    return -1;
                }
            }
            return buffer[ptr++];
        }

        String next() throws IOException {
            int c = read();
            while (c != -1 && c <= 32) {
                c = read();
            }
            if (c == -1) {
                return null;
            }
            StringBuilder sb = new StringBuilder();
            while (c > 32) {
                sb.append((char) c);
                c = read();
            }
            return sb.toString();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }



    @Test(timeout = 5000)
    public void testExample1() throws Exception {
        String input = """
                4 4 1
                1 2 10
                2 4 10
                1 3 15
                3 4 2
                """;
        assertEquals("2", run(input));
    }

    @Test(timeout = 5000)
    public void testExample2() throws Exception {
        String input = """
                3 2 5
                1 2 100
                2 3 200
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample3() throws Exception {
        String input = """
                4 2 2
                1 2 5
                3 4 7
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testExample4() throws Exception {
        String input = """
                4 5 0
                1 2 4
                1 3 1
                3 2 2
                2 4 5
                3 4 10
                """;
        assertEquals("8", run(input));
    }

    @Test(timeout = 5000)
    public void testExample5() throws Exception {
        String input = """
                3 4 1
                1 2 50
                1 2 12
                2 3 30
                2 3 8
                """;
        assertEquals("8", run(input));
    }

    @Test(timeout = 5000)
    public void testExample6() throws Exception {
        String input = """
                4 3 0
                1 2 1000000000
                2 3 1000000000
                3 4 1000000000
                """;
        assertEquals("3000000000", run(input));
    }

    @Test(timeout = 5000)
    public void testExample7() throws Exception {
        String input = """
                5 6 3
                1 5 50
                1 2 10
                2 3 10
                3 4 10
                4 5 10
                2 4 3
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void testExample8() throws Exception {
        String input = """
                6 7 1
                1 2 100
                2 4 40
                4 6 40
                1 3 10
                3 5 90
                5 6 5
                2 5 50
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void testExample9() throws Exception {
        String input = """
                5 6 1
                1 2 15
                2 3 25
                3 5 30
                1 4 40
                4 5 10
                2 4 5
                """;
        assertEquals("10", run(input));
    }

    @Test(timeout = 5000)
    public void testExample10() throws Exception {
        String input = """
                6 8 2
                1 2 700000000
                2 3 900000000
                3 6 800000000
                1 4 500000000
                4 5 950000000
                5 6 600000000
                2 5 400000000
                3 4 300000000
                """;
        assertEquals("300000000", run(input));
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