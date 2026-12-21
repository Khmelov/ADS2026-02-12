package by.bsuir.dsa.csv2026.gr551001.Белозорчик;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final long INF = Long.MAX_VALUE;

    private static final class Edge {
        final int to;
        final int time;
        final int type;

        Edge(int to, int time, int type) {
            this.to = to;
            this.time = time;
            this.type = type;
        }
    }

    private static final class State {
        final long dist;
        final int id;

        State(long dist, int id) {
            this.dist = dist;
            this.id = id;
        }
    }

    private static final class FastScanner {
        private final BufferedReader reader;
        private StringTokenizer tokenizer;

        FastScanner() {
            reader = new BufferedReader(new InputStreamReader(System.in));
        }

        String nextToken() throws IOException {
            while (tokenizer == null || !tokenizer.hasMoreTokens()) {
                String line = reader.readLine();
                if (line == null) {
                    throw new EOFException("Unexpected end of input");
                }
                tokenizer = new StringTokenizer(line);
            }
            return tokenizer.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(nextToken());
        }
    }

    public static void main(String[] args) throws Exception {
        FastScanner fs = new FastScanner();

        int n = fs.nextInt();
        int m = fs.nextInt();
        int k = fs.nextInt();
        int s = fs.nextInt() - 1;
        int t = fs.nextInt() - 1;

        int[][] edges = new int[m][4];
        for (int i = 0; i < m; i++) {
            edges[i][0] = fs.nextInt() - 1;
            edges[i][1] = fs.nextInt() - 1;
            edges[i][2] = fs.nextInt();
            edges[i][3] = fs.nextInt();
        }

        System.out.println(solve(n, k, s, t, edges));
    }

    static long solve(int n, int kLimit, int start, int target, int[][] edges) {
        List<List<Edge>> graph = new ArrayList<List<Edge>>(n);
        for (int i = 0; i < n; i++) {
            graph.add(new ArrayList<Edge>());
        }
        for (int[] e : edges) {
            int u = e[0];
            int v = e[1];
            int time = e[2];
            int type = e[3];
            graph.get(u).add(new Edge(v, time, type));
            graph.get(v).add(new Edge(u, time, type));
        }

        long[] dist = new long[n * (kLimit + 1)];
        Arrays.fill(dist, INF);
        boolean[] done = new boolean[n * (kLimit + 1)];

        PriorityQueue<State> queue = new PriorityQueue<State>(
                (a, b) -> Long.compare(a.dist, b.dist)
        );

        int startId = start;
        dist[startId] = 0L;
        queue.offer(new State(0L, startId));

        while (!queue.isEmpty()) {
            State current = queue.poll();
            if (done[current.id]) {
                continue;
            }
            done[current.id] = true;

            int used = current.id / n;
            int u = current.id % n;

            for (Edge e : graph.get(u)) {
                int nextUsed = used + e.type;
                if (nextUsed > kLimit) {
                    continue;
                }
                int toId = nextUsed * n + e.to;
                long nextDist = current.dist + e.time;
                if (nextDist < dist[toId]) {
                    dist[toId] = nextDist;
                    queue.offer(new State(nextDist, toId));
                }
            }
        }

        long answer = INF;
        for (int k = 0; k <= kLimit; k++) {
            answer = Math.min(answer, dist[k * n + target]);
        }
        return answer == INF ? -1L : answer;
    }

    @Test
    public void testExample1() throws Exception {
        String input = "4 6 1 1 4\n"
                        + "1 2 30 0\n"
                        + "1 2 3 1\n"
                        + "1 3 5 0\n"
                        + "3 2 5 0\n"
                        + "2 4 40 0\n"
                        + "2 4 4 1";

        assertEquals("14", run(input));
    }

    @Test
    public void testExample2() throws Exception {
        String input = "4 3 1 1 4\n"
                        + "1 2 10 0\n"
                        + "2 4 8 1\n"
                        + "1 4 25 0";

        assertEquals("18", run(input));
    }

    @Test
    public void testExample3() throws Exception {
        String input = "3 2 1 1 3\n"
                        + "1 2 5 1\n"
                        + "2 3 7 1";

        assertEquals("-1", run(input));
    }

    @Test
    public void testExample4() throws Exception {
        String input = "1 0 50 1 1";

        assertEquals("0", run(input));
    }

    @Test
    public void testExample5() throws Exception {
        String input = "5 6 0 5 1\n"
                        + "2 5 100 0\n"
                        + "2 5 17 0\n"
                        + "1 2 1 1\n"
                        + "3 2 20 0\n"
                        + "1 3 30 0\n"
                        + "4 5 2 1";

        assertEquals("67", run(input));
    }

    @Test
    public void testExample6() throws Exception {
        String input = "6 6 2 1 6\n"
                        + "1 2 1000000000 0\n"
                        + "2 3 1000000000 0\n"
                        + "3 4 1000000000 0\n"
                        + "4 5 1000000000 0\n"
                        + "5 6 1000000000 0\n"
                        + "1 4 1000000000 1";

        assertEquals("3000000000", run(input));
    }

    @Test
    public void testExample7() throws Exception {
        String input = "7 9 3 1 7\n"
                        + "1 2 5 0\n"
                        + "2 7 18 1\n"
                        + "1 3 6 0\n"
                        + "3 7 11 0\n"
                        + "1 4 2 1\n"
                        + "4 5 2 1\n"
                        + "5 7 60 0\n"
                        + "4 6 3 0\n"
                        + "6 7 12 1";

        assertEquals("17", run(input));
    }

    @Test
    public void testExample8() throws Exception {
        String input = "2500 18 50 1 2500\n"
                        + "1 2492 1000000000 0\n"
                        + "1 2492 900000000 1\n"
                        + "2492 2493 1000000000 0\n"
                        + "2492 2493 880000000 1\n"
                        + "2493 2494 1000000000 0\n"
                        + "2493 2494 950000000 1\n"
                        + "2494 2495 1000000000 0\n"
                        + "2494 2495 870000000 1\n"
                        + "2495 2496 1000000000 0\n"
                        + "2495 2496 910000000 1\n"
                        + "2496 2497 1000000000 0\n"
                        + "2496 2497 895000000 1\n"
                        + "2497 2498 1000000000 0\n"
                        + "2497 2498 930000000 1\n"
                        + "2498 2499 1000000000 0\n"
                        + "2498 2499 860000000 1\n"
                        + "2499 2500 1000000000 0\n"
                        + "2499 2500 925000000 1";

        assertEquals("8120000000", run(input));
    }

    @Test
    public void testExample9() throws Exception {
        String input = "2500 18 5 2500 1\n"
                        + "2500 2401 10 0\n"
                        + "31 21 13 0\n"
                        + "22 32 16 0\n"
                        + "33 23 19 0\n"
                        + "24 34 22 0\n"
                        + "35 25 25 0\n"
                        + "1 41 28 0\n"
                        + "2500 21 30 1\n"
                        + "2401 21 40 1\n"
                        + "21 22 50 1\n"
                        + "31 32 45 1\n"
                        + "22 23 60 1\n"
                        + "32 23 55 1\n"
                        + "23 24 70 1\n"
                        + "33 24 65 1\n"
                        + "24 25 80 1\n"
                        + "34 35 85 1\n"
                        + "25 1 90 1";

        assertEquals("-1", run(input));
    }

    @Test
    public void testExample10() throws Exception {
        String input = "100 15 6 1 100\n"
                        + "12 1 550000000 1\n"
                        + "1 12 200000000 1\n"
                        + "12 1 990000000 0\n"
                        + "12 25 990000000 0\n"
                        + "25 12 250000000 1\n"
                        + "25 38 700000000 0\n"
                        + "38 25 820000000 1\n"
                        + "38 51 710000000 0\n"
                        + "51 38 830000000 1\n"
                        + "51 64 720000000 0\n"
                        + "64 51 840000000 1\n"
                        + "64 77 730000000 0\n"
                        + "77 64 850000000 1\n"
                        + "77 100 740000000 0\n"
                        + "100 77 860000000 1";

        assertEquals("4050000000", run(input));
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