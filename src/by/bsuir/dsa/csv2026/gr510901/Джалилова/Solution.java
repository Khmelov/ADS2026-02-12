package by.bsuir.dsa.csv2026.gr510901.Джалилова;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    private static final long INF = Long.MAX_VALUE / 4;

    private static class Edge {
        final int to;
        final long weight;

        Edge(int to, long weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    private static class State implements Comparable<State> {
        final int vertex;
        final long dist;

        State(int vertex, long dist) {
            this.vertex = vertex;
            this.dist = dist;
        }

        @Override
        public int compareTo(State other) {
            return Long.compare(this.dist, other.dist);
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String firstLine = reader.readLine();
        if (firstLine == null || firstLine.trim().isEmpty()) {
            return;
        }

        StringTokenizer st = new StringTokenizer(firstLine);
        int n = Integer.parseInt(st.nextToken());
        int m = Integer.parseInt(st.nextToken());
        int s = Integer.parseInt(st.nextToken());
        int t = Integer.parseInt(st.nextToken());

        List<List<Edge>> forwardGraph = new ArrayList<>(n + 1);
        List<List<Edge>> backwardGraph = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            forwardGraph.add(new ArrayList<>());
            backwardGraph.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            String line = reader.readLine();
            while (line != null && line.trim().isEmpty()) {
                line = reader.readLine();
            }
            st = new StringTokenizer(line);
            int u = Integer.parseInt(st.nextToken());
            int v = Integer.parseInt(st.nextToken());
            long l = Long.parseLong(st.nextToken());
            long c = Long.parseLong(st.nextToken());

            long weight = l * (10L + c);
            forwardGraph.get(u).add(new Edge(v, weight));
            backwardGraph.get(v).add(new Edge(u, weight));
        }

        bidirectionalDijkstra(n, s, t, forwardGraph, backwardGraph);
    }

    private static void bidirectionalDijkstra(
            int n,
            int s,
            int t,
            List<List<Edge>> forwardGraph,
            List<List<Edge>> backwardGraph
    ) {
        if (s == t) {
            System.out.println(0);
            System.out.println(s);
            return;
        }

        long[] distF = new long[n + 1];
        long[] distB = new long[n + 1];
        int[] parentF = new int[n + 1];
        int[] parentB = new int[n + 1];

        Arrays.fill(distF, INF);
        Arrays.fill(distB, INF);
        Arrays.fill(parentF, -1);
        Arrays.fill(parentB, -1);

        distF[s] = 0L;
        distB[t] = 0L;

        PriorityQueue<State> pqF = new PriorityQueue<>();
        PriorityQueue<State> pqB = new PriorityQueue<>();
        pqF.add(new State(s, 0L));
        pqB.add(new State(t, 0L));

        long bestDist = INF;
        int bestMeeting = -1;

        while (!pqF.isEmpty() && !pqB.isEmpty()) {
            long minF = pqF.peek().dist;
            long minB = pqB.peek().dist;

            if (minF + minB >= bestDist) {
                break;
            }

            if (minF <= minB) {
                State cur = pqF.poll();
                int u = cur.vertex;
                if (cur.dist > distF[u]) {
                    continue;
                }

                for (Edge edge : forwardGraph.get(u)) {
                    int v = edge.to;
                    long newDist = distF[u] + edge.weight;
                    if (newDist < distF[v]) {
                        distF[v] = newDist;
                        parentF[v] = u;
                        pqF.add(new State(v, newDist));

                        if (distB[v] < INF && newDist + distB[v] < bestDist) {
                            bestDist = newDist + distB[v];
                            bestMeeting = v;
                        }
                    }
                }
            } else {
                State cur = pqB.poll();
                int u = cur.vertex;
                if (cur.dist > distB[u]) {
                    continue;
                }

                for (Edge edge : backwardGraph.get(u)) {
                    int v = edge.to;
                    long newDist = distB[u] + edge.weight;
                    if (newDist < distB[v]) {
                        distB[v] = newDist;
                        parentB[v] = u;
                        pqB.add(new State(v, newDist));

                        if (distF[v] < INF && distF[v] + newDist < bestDist) {
                            bestDist = distF[v] + newDist;
                            bestMeeting = v;
                        }
                    }
                }
            }
        }

        if (bestDist == INF || bestMeeting == -1) {
            System.out.println(-1);
            return;
        }

        List<Integer> path = new ArrayList<>();
        for (int curr = bestMeeting; curr != -1; curr = parentF[curr]) {
            path.add(curr);
        }
        Collections.reverse(path);

        for (int curr = parentB[bestMeeting]; curr != -1; curr = parentB[curr]) {
            path.add(curr);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(path.get(i));
        }

        System.out.println(bestDist);
        System.out.println(sb);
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
    public void testCase1() throws Exception {
        String input = """
                4 5 1 4
                1 2 100 0
                2 4 100 0
                1 3 80 5
                3 4 80 5
                1 4 150 8
                """;

        assertEquals("""
                2000
                1 2 4""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase2() throws Exception {
        String input = """
                3 2 1 3
                1 2 50 2
                3 2 40 0
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase3() throws Exception {
        String input = """
                3 1 2 2
                1 3 100 5
                """;

        assertEquals("""
                0
                2""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase4() throws Exception {
        String input = """
                5 0 1 5
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase5() throws Exception {
        String input = """
                2 1 1 2
                2 1 10 0
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase6() throws Exception {
        String input = """
                3 4 1 3
                1 1 50 0
                1 2 100 9
                1 2 120 1
                2 3 50 0
                """;

        assertEquals("""
                1820
                1 2 3""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase7() throws Exception {
        String input = """
                5 6 1 5
                1 5 300 10
                1 2 100 0
                2 3 100 0
                3 4 100 0
                4 5 100 1
                1 3 250 4
                """;

        assertEquals("""
                4100
                1 2 3 4 5""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase8() throws Exception {
        String input = """
                6 4 1 6
                1 2 10 0
                2 3 10 0
                4 5 10 0
                5 6 10 0
                """;

        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void testCase9() throws Exception {
        String input = """
                4 3 4 1
                4 3 15 10
                3 2 25 10
                2 1 10 10
                """;

        assertEquals("""
                1000
                4 3 2 1""".trim(), run(input));
    }

    @Test(timeout = 5000)
    public void testCase10() throws Exception {
        String input = """
                4 3 1 4
                1 2 1000000 10
                2 3 1000000 10
                3 4 1000000 10
                """;

        assertEquals("""
                60000000
                1 2 3 4""".trim(), run(input));
    }
}