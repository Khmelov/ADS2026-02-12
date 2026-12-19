package by.bsuir.dsa.csv2026.gr510901.Кириленко;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Solution {
    private static final long INF = Long.MAX_VALUE / 4;

    private static final class Edge {
        final int to;
        final long w;
        Edge(int to, long w) { this.to = to; this.w = w; }
    }

    private static final class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;
        FastScanner(InputStream in) {
            br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        }
        private String next() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) throw new EOFException();
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }
        int nextInt() throws IOException { return Integer.parseInt(next()); }
        long nextLong() throws IOException { return Long.parseLong(next()); }
    }

    public static void main(String[] args) throws IOException {
        FastScanner fs = new FastScanner(System.in);
        int V = fs.nextInt(), E = fs.nextInt(), S = fs.nextInt(), T = fs.nextInt();
        long D = fs.nextLong();

        long[] b = new long[V + 1];
        for (int i = 1; i <= V; i++) b[i] = fs.nextLong();

        List<List<Edge>> adj = new ArrayList<>(V + 1);
        for (int i = 0; i <= V; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[V + 1];
        for (int i = 0; i < E; i++) {
            int u = fs.nextInt(), v = fs.nextInt();
            long w = fs.nextLong();
            adj.get(u).add(new Edge(v, w));
            indeg[v]++;
        }

        int[] topo = new int[V], pos = new int[V + 1];
        int qh = 0, qt = 0;
        for (int i = 1; i <= V; i++) if (indeg[i] == 0) topo[qt++] = i;
        while (qh < qt) {
            int u = topo[qh];
            pos[u] = qh++;
            for (Edge e : adj.get(u)) if (--indeg[e.to] == 0) topo[qt++] = e.to;
        }

        int posS = pos[S], posT = pos[T];
        if (posS >= posT) {
            System.out.println("-1");
            return;
        }

        long[] best = new long[V + 1];
        int[] prevAnchor = new int[V + 1];
        Arrays.fill(best, INF);
        Arrays.fill(prevAnchor, -1);
        best[S] = 0;

        long[] dist = new long[V + 1];
        long bestTotal = INF;
        int lastAnchor = -1;

        for (int i = posS; i < posT; i++) {
            int s = topo[i];
            if (best[s] == INF) continue;

            for (int j = i; j <= posT; j++) dist[topo[j]] = INF;
            dist[s] = 0;

            for (int j = i; j < posT; j++) {
                int u = topo[j];
                long du = dist[u];
                if (du == INF) continue;
                for (Edge e : adj.get(u)) {
                    if (pos[e.to] <= posT) {
                        long nd = du + e.w;
                        if (nd <= D && nd < dist[e.to]) dist[e.to] = nd;
                    }
                }
            }

            if (dist[T] <= D && best[s] + dist[T] < bestTotal) {
                bestTotal = best[s] + dist[T];
                lastAnchor = s;
            }
            for (int j = i + 1; j < posT; j++) {
                int y = topo[j];
                if (b[y] > 0 && dist[y] <= D) {
                    long cand = best[s] + dist[y] + b[y];
                    if (cand < best[y]) {
                        best[y] = cand;
                        prevAnchor[y] = s;
                    }
                }
            }
        }

        if (bestTotal == INF) {
            System.out.println("-1");
            return;
        }

        List<Integer> anchors = new ArrayList<>();
        anchors.add(T);
        for (int cur = lastAnchor; cur != -1; cur = prevAnchor[cur]) anchors.add(cur);
        Collections.reverse(anchors);

        int[] parent = new int[V + 1];
        List<Integer> path = new ArrayList<>();
        path.add(S);

        for (int k = 0; k + 1 < anchors.size(); k++) {
            int a = anchors.get(k), z = anchors.get(k + 1);
            int pa = pos[a], pz = pos[z];
            for (int j = pa; j <= pz; j++) {
                dist[topo[j]] = INF;
                parent[topo[j]] = -1;
            }
            dist[a] = 0;
            for (int j = pa; j < pz; j++) {
                int u = topo[j];
                long du = dist[u];
                if (du == INF) continue;
                for (Edge e : adj.get(u)) {
                    if (pos[e.to] <= pz) {
                        long nd = du + e.w;
                        if (nd <= D && nd < dist[e.to]) {
                            dist[e.to] = nd;
                            parent[e.to] = u;
                        }
                    }
                }
            }
            List<Integer> leg = new ArrayList<>();
            for (int cur = z; cur != a; cur = parent[cur]) leg.add(cur);
            Collections.reverse(leg);
            path.addAll(leg);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(bestTotal).append('\n').append(path.size());
        for (int v : path) sb.append(' ').append(v);
        sb.append('\n');
        int m = anchors.size() - 2;
        sb.append(m);
        for (int i = 1; i <= m; i++) sb.append(' ').append(anchors.get(i));
        sb.append('\n');
        System.out.print(sb);
    }

    private String run(String input) throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        InputStream oldIn = System.in;
        PrintStream oldOut = System.out;
        try {
            System.setIn(in);
            System.setOut(new PrintStream(out, true, "UTF-8"));
            main(new String[0]);
        } finally {
            System.setIn(oldIn);
            System.setOut(oldOut);
        }
        return out.toString("UTF-8").trim().replace("\r\n", "\n");
    }

    @Test public void test1() throws Exception {
        assertEquals("19\n4 1 2 3 4\n1 2", run("4 3 1 4 10\n0 4 0 0\n1 2 6\n2 3 6\n3 4 3\n"));
    }
    @Test public void test2() throws Exception {
        assertEquals("-1", run("3 2 1 3 10\n0 0 0\n1 2 6\n2 3 6\n"));
    }
    @Test public void test3() throws Exception {
        assertEquals("18\n4 1 2 3 4\n1 2", run("4 3 1 4 10\n0 3 0 0\n1 2 5\n2 3 5\n3 4 5\n"));
    }
    @Test public void test4() throws Exception {
        assertEquals("7\n2 1 2\n0", run("2 1 1 2 10\n0 5\n1 2 7\n"));
    }
    @Test public void test5() throws Exception {
        assertEquals("9\n4 4 3 2 1\n0", run("4 3 4 1 10\n0 0 0 0\n4 3 3\n3 2 4\n2 1 2\n"));
    }
    @Test public void test6() throws Exception {
        assertEquals("9\n3 1 2 4\n0", run("4 3 1 4 10\n0 0 0 0\n1 4 11\n1 2 4\n2 4 5\n"));
    }
    @Test public void test7() throws Exception {
        assertEquals("3\n2 1 2\n0", run("2 2 1 2 10\n0 0\n1 2 8\n1 2 3\n"));
    }
    @Test public void test8() throws Exception {
        assertEquals("15\n4 1 2 3 4\n1 2", run("4 3 1 4 10\n0 3 0 0\n1 2 4\n2 3 4\n3 4 4\n"));
    }
    @Test public void test9() throws Exception {
        assertEquals("25\n5 1 2 3 4 5\n2 2 4", run("5 4 1 5 10\n0 2 0 3 0\n1 2 5\n2 3 5\n3 4 5\n4 5 5\n"));
    }
    @Test public void test10() throws Exception {
        assertEquals("-1", run("4 2 1 4 10\n0 0 0 0\n1 2 3\n2 3 3\n"));
    }
}