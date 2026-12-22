package by.bsuir.dsa.csv2026.gr510901.Полторак;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static class Edge {
        final int to;
        final long weight;
        final int type;

        Edge(int to, long weight, int type) {
            this.to = to;
            this.weight = weight;
            this.type = type;
        }
    }

    private static class State {
        final long dist;
        final int node;
        final int lastType;

        State(long dist, int node, int lastType) {
            this.dist = dist;
            this.node = node;
            this.lastType = lastType;
        }
    }

    private static class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;

        FastScanner(InputStream in) {
            this.br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }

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

    public static void main(String[] args) throws Exception {
        FastScanner scanner = new FastScanner(System.in);
        String firstToken = scanner.next();
        if (firstToken == null) {
            return;
        }

        int n = Integer.parseInt(firstToken);
        int m = scanner.nextInt();
        int s = scanner.nextInt();
        int t = scanner.nextInt();
        long p = scanner.nextLong();

        List<List<Edge>> adj = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt();
            int v = scanner.nextInt();
            long w = scanner.nextLong();
            int type = scanner.nextInt();
            adj.get(u).add(new Edge(v, w, type));
        }

        if (s == t) {
            System.out.println(0);
            return;
        }

        long inf = Long.MAX_VALUE / 4;
        long[][] dist = new long[n + 1][2];
        for (int i = 0; i <= n; i++) {
            Arrays.fill(dist[i], inf);
        }

        PriorityQueue<State> pq = new PriorityQueue<>(Comparator.comparingLong(state -> state.dist));
        for (Edge edge : adj.get(s)) {
            if (edge.weight < dist[edge.to][edge.type]) {
                dist[edge.to][edge.type] = edge.weight;
                pq.offer(new State(edge.weight, edge.to, edge.type));
            }
        }

        while (!pq.isEmpty()) {
            State current = pq.poll();
            if (current.dist > dist[current.node][current.lastType]) {
                continue;
            }
            if (current.node == t) {
                System.out.println(current.dist);
                return;
            }

            for (Edge edge : adj.get(current.node)) {
                long penalty = (edge.type != current.lastType) ? p : 0L;
                long nextDist = current.dist + edge.weight + penalty;
                if (nextDist < dist[edge.to][edge.type]) {
                    dist[edge.to][edge.type] = nextDist;
                    pq.offer(new State(nextDist, edge.to, edge.type));
                }
            }
        }

        long ans = Math.min(dist[t][0], dist[t][1]);
        System.out.println(ans == inf ? -1 : ans);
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

    @Test(timeout = 5000)
    public void test1_sampleProtocolSwitchTradeOff() throws Exception {
        String input = """
                3 3 1 3 5
                1 2 4 0
                1 2 6 1
                2 3 5 1
                """;
        assertEquals("11", run(input));
    }

    @Test(timeout = 5000)
    public void test2_sampleUnreachableWithCycle() throws Exception {
        String input = """
                4 3 1 4 10
                1 2 3 0
                2 3 4 1
                3 1 2 0
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test3_minimalGraphSameSourceAndTarget() throws Exception {
        String input = """
                1 0 1 1 100
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test4_emptyGraphDifferentSourceAndTarget() throws Exception {
        String input = """
                5 0 2 4 0
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test5_sameSourceAndTargetInCyclicGraph() throws Exception {
        String input = """
                3 3 2 2 50
                2 1 10 0
                1 3 10 1
                3 2 10 0
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test6_zeroPenaltyWithLoopsAndParallelEdges() throws Exception {
        String input = """
                4 6 1 4 0
                1 1 5 0
                1 2 10 0
                1 2 7 1
                2 3 8 0
                3 4 6 1
                2 4 20 0
                """;
        assertEquals("21", run(input));
    }

    @Test(timeout = 5000)
    public void test7_alternatingSwitchesVsHomogeneousDetour() throws Exception {
        String input = """
                5 6 1 5 100
                1 2 10 0
                2 3 10 1
                3 4 10 0
                4 5 10 1
                1 3 120 0
                3 5 120 0
                """;
        assertEquals("240", run(input));
    }

    @Test(timeout = 5000)
    public void test8_64BitIntegerOverflowCheck() throws Exception {
        String input = """
                10 9 1 10 1000000000
                1 2 1000000000 1
                2 3 1000000000 0
                3 4 1000000000 1
                4 5 1000000000 0
                5 6 1000000000 1
                6 7 1000000000 0
                7 8 1000000000 1
                8 9 1000000000 0
                9 10 1000000000 1
                """;
        assertEquals("17000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test9_hubTopologyBranching() throws Exception {
        String input = """
                7 10 1 7 15
                1 4 10 0
                1 4 18 1
                2 4 5 1
                3 4 7 0
                4 5 12 1
                4 6 8 0
                4 7 25 1
                4 7 32 0
                5 7 6 1
                6 7 14 0
                """;
        assertEquals("32", run(input));
    }

    @Test(timeout = 5000)
    public void test10_maxWeightsCycleTrapsAndDeadEnds() throws Exception {
        String input = """
                8 12 1 8 1000000000
                1 2 1000000000 0
                2 3 1000000000 1
                3 4 1000000000 0
                4 5 1000000000 1
                5 8 1000000000 0
                1 6 900000000 1
                6 7 900000000 1
                7 6 100000000 1
                6 4 950000000 1
                4 8 1000000000 1
                2 1 500000000 0
                5 3 200000000 1
                """;
        assertEquals("2850000000", run(input));
    }
}