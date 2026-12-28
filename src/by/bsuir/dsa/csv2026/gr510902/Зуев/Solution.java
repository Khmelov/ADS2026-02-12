package by.bsuir.dsa.csv2026.gr510902.Зуев;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class Solution {
    private static final long INF = Long.MAX_VALUE / 4;

    private static final class Edge {
        final int to, w;
        Edge(int to, int w) { this.to = to; this.w = w; }
    }

    private static final class State implements Comparable<State> {
        final int node;
        final long dist;
        State(int node, long dist) { this.node = node; this.dist = dist; }
        @Override
        public int compareTo(State o) { return Long.compare(this.dist, o.dist); }
    }

    private static final class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;
        FastScanner(InputStream in) {
            this.br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        int nextInt() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) throw new IOException("Unexpected EOF");
                st = new StringTokenizer(line);
            }
            return Integer.parseInt(st.nextToken());
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner(System.in);
        int n = fs.nextInt(), m = fs.nextInt();
        int total = 2 * n;
        List<List<Edge>> g = new ArrayList<>(total);
        for (int i = 0; i < total; i++) g.add(new ArrayList<>());

        for (int i = 0; i < n; i++) {
            int c = fs.nextInt(), d = fs.nextInt();
            if (c >= 0) g.get(2 * i).add(new Edge(2 * i + 1, c));
            if (d >= 0) g.get(2 * i + 1).add(new Edge(2 * i, d));
        }
        for (int j = 0; j < m; j++) {
            int u = fs.nextInt() - 1, v = fs.nextInt() - 1;
            int r = fs.nextInt(), z = fs.nextInt();
            if (r >= 0) g.get(2 * u).add(new Edge(2 * v, r));
            if (z >= 0) g.get(2 * u + 1).add(new Edge(2 * v + 1, z));
        }

        long[] dist = new long[total];
        Arrays.fill(dist, INF);
        int target = 2 * (n - 1);
        dist[0] = 0L;

        PriorityQueue<State> pq = new PriorityQueue<>();
        pq.add(new State(0, 0L));
        while (!pq.isEmpty()) {
            State cur = pq.poll();
            if (cur.dist > dist[cur.node]) continue;
            if (cur.node == target) break;
            for (Edge e : g.get(cur.node)) {
                long nd = cur.dist + e.w;
                if (nd < dist[e.to]) {
                    dist[e.to] = nd;
                    pq.add(new State(e.to, nd));
                }
            }
        }
        System.out.println(dist[target] == INF ? -1 : dist[target]);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        System.setIn(in);
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8.name()));
        try {
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString(StandardCharsets.UTF_8.name()).trim().replace("\r\n", "\n");
    }

    @Test(timeout = 5000)
    public void test01SampleCloudGateway() throws Exception {
        String input = "4 4\n500 200\n20 10\n-1 -1\n-1 15\n"
            + "1 2 30 10\n2 3 400 80\n3 4 350 70\n1 3 420 90\n";
        assertEquals("215", run(input));
    }

    @Test(timeout = 5000)
    public void test02SampleSecurityTrap() throws Exception {
        String input = "4 4\n10 10\n-1 -1\n10 15\n-1 -1\n"
            + "1 2 100 5\n2 4 20 -1\n1 3 100 20\n3 4 25 -1\n";
        assertEquals("70", run(input));
    }

    @Test(timeout = 5000)
    public void test03MinimalSingleServer() throws Exception {
        assertEquals("0", run("1 0\n-1 -1\n"));
    }

    @Test(timeout = 5000)
    public void test04UnreachableRawState() throws Exception {
        String input = "4 4\n10 -1\n-1 -1\n5 -1\n-1 -1\n"
            + "1 2 -1 15\n2 3 -1 20\n3 4 10 25\n2 4 -1 30\n";
        assertEquals("-1", run(input));
    }

    @Test(timeout = 5000)
    public void test05DoubleCompressionCycle() throws Exception {
        String input = "6 8\n26 -1\n50 15\n20 40\n-1 -1\n30 10\n-1 18\n"
            + "1 2 300 40\n2 3 35 -1\n3 4 280 45\n4 6 260 50\n"
            + "3 5 100 30\n5 6 40 -1\n1 3 500 500\n2 6 900 -1\n";
        assertEquals("216", run(input));
    }

    @Test(timeout = 5000)
    public void test06DetourDecompressFromTarget() throws Exception {
        String input = "4 6\n15 -1\n-1 -1\n50 12\n-1 -1\n"
            + "1 2 2000 30\n2 4 2000 25\n4 3 500 8\n3 4 9 -1\n1 4 5000 -1\n2 3 1500 -1\n";
        assertEquals("99", run(input));
    }

    @Test(timeout = 5000)
    public void test07ParallelSelfLoopsAndZeroCycle() throws Exception {
        String input = "5 13\n0 5\n-1 0\n100 100\n0 -1\n-1 0\n"
            + "1 1 0 0\n1 2 500 20\n1 2 450 5\n1 2 -1 -1\n2 2 10 10\n"
            + "2 3 0 -1\n2 3 -1 100\n3 4 0 50\n4 3 0 50\n"
            + "4 5 400 7\n4 5 300 12\n4 5 -1 4\n3 5 50 50\n";
        assertEquals("9", run(input));
    }

    @Test(timeout = 5000)
    public void test08Int32Overflow() throws Exception {
        String input = "8 10\n1000000000 1000000000\n500000000 500000000\n-1 -1\n"
            + "100000000 200000000\n300000000 100000000\n-1 -1\n0 1000000000\n-1 400000000\n"
            + "1 2 900000000 900000000\n2 3 1000000000 600000000\n3 4 1000000000 600000000\n"
            + "4 5 800000000 -1\n5 6 1000000000 500000000\n6 8 1000000000 500000000\n"
            + "1 4 1000000000 1000000000\n4 7 950000000 950000000\n7 8 950000000 950000000\n"
            + "1 8 -1 1000000000\n";
        assertEquals("2400000000", run(input));
    }

    @Test(timeout = 5000)
    public void test09AlternatingPipelineOverflow() throws Exception {
        String input = "10 14\n400000000 -1\n-1 -1\n150000000 120000000\n100000000 100000000\n"
            + "-1 -1\n150000000 120000000\n100000000 100000000\n-1 -1\n-1 -1\n-1 350000000\n"
            + "1 2 950000000 550000000\n2 3 -1 600000000\n2 3 1000000000 -1\n3 4 800000000 -1\n"
            + "4 5 950000000 550000000\n5 6 -1 600000000\n5 6 1000000000 -1\n6 7 800000000 -1\n"
            + "7 8 950000000 550000000\n8 9 -1 600000000\n9 10 950000000 550000000\n"
            + "3 1 700000000 400000000\n4 6 1000000000 1000000000\n9 7 500000000 300000000\n";
        assertEquals("6420000000", run(input));
    }

    @Test(timeout = 5000)
    public void test10MixedTopologyStress() throws Exception {
        String input = "10 19\n450000000 200000000\n52000000 23000000\n-1 -1\n0 44000000\n"
            + "69000000 28000000\n-1 -1\n118000000 -1\n-1 8000000\n59000000 33000000\n-1 180000000\n"
            + "1 2 920000000 430000000\n1 3 640000000 -1\n2 4 800000000 360000000\n"
            + "3 4 -1 350000000\n3 5 740000000 200000000\n4 5 -1 -1\n4 6 660000000 360000000\n"
            + "5 6 540000000 360000000\n5 7 610000000 -1\n6 8 -1 210000000\n6 8 880000000 -1\n"
            + "7 8 500000000 270000000\n8 9 770000000 -1\n8 10 990000000 420000000\n"
            + "9 10 740000000 370000000\n9 10 920000000 230000000\n6 4 600000000 200000000\n"
            + "10 8 520000000 480000000\n7 7 0 0\n";
        assertEquals("2410000000", run(input));
    }
}
