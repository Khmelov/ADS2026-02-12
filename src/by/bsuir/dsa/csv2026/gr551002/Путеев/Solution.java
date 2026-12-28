package by.bsuir.dsa.csv2026.gr551002.Путеев;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Solution {
    private static final long INF = (long) 1e18;

    private static class Edge {
        final int to;
        final int weight;

        Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner();
        if (!sc.hasNext()) {
            return;
        }

        int n = sc.nextInt();
        int m = sc.nextInt();
        int s = sc.nextInt();

        long[] p = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            p[i] = sc.nextLong();
        }

        List<List<Edge>> fwd = new ArrayList<>(n + 1);
        List<List<Edge>> bwd = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            fwd.add(new ArrayList<>());
            bwd.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int u = sc.nextInt();
            int v = sc.nextInt();
            int w = sc.nextInt();
            fwd.get(u).add(new Edge(v, w));
            bwd.get(v).add(new Edge(u, w));
        }

        // Forward Dijkstra: earliest time each node finishes applying the config.
        long[] ready = new long[n + 1];
        Arrays.fill(ready, INF);
        ready[s] = 0;

        PriorityQueue<long[]> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
        pq.add(new long[]{0L, s});

        while (!pq.isEmpty()) {
            long[] cur = pq.poll();
            long d = cur[0];
            int u = (int) cur[1];
            if (d > ready[u]) {
                continue;
            }
            for (Edge e : fwd.get(u)) {
                if (e.to == s) {
                    continue;
                }
                long nd = d + e.weight + p[e.to];
                if (nd < ready[e.to]) {
                    ready[e.to] = nd;
                    pq.add(new long[]{nd, e.to});
                }
            }
        }

        // Backward Dijkstra (on transposed graph): shortest ACK travel time to S.
        long[] ackDist = new long[n + 1];
        Arrays.fill(ackDist, INF);
        ackDist[s] = 0;
        pq.add(new long[]{0L, s});

        while (!pq.isEmpty()) {
            long[] cur = pq.poll();
            long d = cur[0];
            int u = (int) cur[1];
            if (d > ackDist[u]) {
                continue;
            }
            for (Edge e : bwd.get(u)) {
                long nd = d + e.weight;
                if (nd < ackDist[e.to]) {
                    ackDist[e.to] = nd;
                    pq.add(new long[]{nd, e.to});
                }
            }
        }

        long ans = 0;
        for (int i = 1; i <= n; i++) {
            if (i == s) {
                continue;
            }
            if (ready[i] == INF || ackDist[i] == INF) {
                System.out.println(-1);
                return;
            }
            ans = Math.max(ans, ready[i] + ackDist[i]);
        }

        System.out.println(ans);
    }

    private static class FastScanner {
        private final BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        private StringTokenizer st;

        boolean hasNext() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) {
                    return false;
                }
                st = new StringTokenizer(line);
            }
            return true;
        }

        String next() throws IOException {
            hasNext();
            return st.nextToken();
        }

        int nextInt() throws IOException {
            return Integer.parseInt(next());
        }

        long nextLong() throws IOException {
            return Long.parseLong(next());
        }
    }
}