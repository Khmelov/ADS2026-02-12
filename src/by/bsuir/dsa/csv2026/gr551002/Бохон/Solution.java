package by.bsuir.dsa.csv2026.gr551002.Бохон;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.StringTokenizer;

import static org.junit.Assert.assertEquals;

public class Solution {

    static class Edge implements Comparable<Edge> {
        final int u;
        final int v;
        final int w;

        Edge(int u, int v, int w) {
            this.u = u;
            this.v = v;
            this.w = w;
        }

        @Override
        public int compareTo(Edge other) {
            return Integer.compare(this.w, other.w);
        }
    }

    static class DSU {
        final int[] parent;
        final int[] size;
        int components;

        DSU(int n) {
            parent = new int[n + 1];
            size = new int[n + 1];
            components = n;
            for (int i = 0; i <= n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] == x) {
                return x;
            }
            parent[x] = find(parent[x]);
            return parent[x];
        }

        boolean unite(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) {
                return false;
            }
            if (size[a] < size[b]) {
                int tmp = a;
                a = b;
                b = tmp;
            }
            parent[b] = a;
            size[a] += size[b];
            components--;
            return true;
        }
    }

    static class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;

        FastScanner(InputStream in) {
            br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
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
            String token = next();
            if (token == null) {
                return Integer.MIN_VALUE;
            }
            return Integer.parseInt(token);
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner scanner = new FastScanner(System.in);
        int n = scanner.nextInt();
        if (n == Integer.MIN_VALUE) {
            return;
        }
        int m = scanner.nextInt();
        if (m == Integer.MIN_VALUE) {
            return;
        }

        Edge[] edges = new Edge[m];
        int actualEdges = 0;
        for (int i = 0; i < m; i++) {
            int u = scanner.nextInt();
            int v = scanner.nextInt();
            int w = scanner.nextInt();
            if (u == Integer.MIN_VALUE || v == Integer.MIN_VALUE || w == Integer.MIN_VALUE) {
                break;
            }
            edges[actualEdges++] = new Edge(u, v, w);
        }

        Arrays.sort(edges, 0, actualEdges);

        DSU dsu = new DSU(n);
        long totalCost = 0L;

        for (int i = 0; i < actualEdges; i++) {
            Edge e = edges[i];
            if (dsu.unite(e.u, e.v)) {
                totalCost += e.w;
                if (dsu.components == 1) {
                    break;
                }
            }
        }

        if (dsu.components > 1) {
            System.out.println(-1);
        } else {
            System.out.println(totalCost);
        }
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
    public void test1BasicExample() throws Exception {
        String input = """
                4 5
                1 2 4
                1 3 1
                2 3 2
                2 4 5
                3 4 3
                """;
        assertEquals("6", run(input));
    }

    @Test(timeout = 5000)
    public void test2MinimalConnectedGraph() throws Exception {
        String input = """
                1 0
                """;
        assertEquals("0", run(input));
    }

    @Test(timeout = 5000)
    public void test3DisconnectedTwoPairs() throws Exception {
        String input = """
                4 2
                1 2 10
                3 4 20
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test4SelfLoopParallelAndCycleEdges() throws Exception {
        String input = """
                3 6
                1 1 5
                1 2 10
                1 2 4
                2 3 7
                1 3 12
                2 3 9
                """;
        assertEquals("11", run(input));
    }

    @Test(timeout = 5000)
    public void test5EqualEdgeWeights() throws Exception {
        String input = """
                4 5
                1 2 5
                2 3 5
                3 4 5
                4 1 5
                1 3 5
                """;
        assertEquals("15", run(input));
    }

    @Test(timeout = 5000)
    public void test6DisconnectedTwoVerticesZeroEdges() throws Exception {
        String input = """
                2 0
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test7StarGraph() throws Exception {
        String input = """
                5 4
                1 2 100
                1 3 200
                1 4 300
                1 5 400
                """;
        assertEquals("1000", run(input));
    }

    @Test(timeout = 5000)
    public void test8TrianglePlusIsolatedVertex() throws Exception {
        String input = """
                4 3
                1 2 1
                2 3 2
                1 3 3
                """;
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test9OverflowInt32OnSmallGraph() throws Exception {
        String input = """
                5 4
                1 2 1000000000
                2 3 1000000000
                3 4 1000000000
                4 5 1000000000
                """;
        assertEquals("4000000000", run(input));
    }

    @Test(timeout = 5000)
    public void test10MaxConstraintsCycle() throws Exception {
        int n = 200_000;
        int m = 200_000;
        StringBuilder sb = new StringBuilder(m * 24);
        sb.append(n).append(' ').append(m).append('\n');
        for (int i = 1; i < n; i++) {
            sb.append(i).append(' ').append(i + 1).append(" 1000000000\n");
        }
        sb.append("1 ").append(n).append(" 1000000000\n");

        assertEquals("199999000000000", run(sb.toString()));
    }
}
