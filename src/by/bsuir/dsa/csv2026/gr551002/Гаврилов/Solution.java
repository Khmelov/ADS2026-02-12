package by.bsuir.dsa.csv2026.gr551002.Гаврилов;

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
    private static final class FastScanner {
        private final BufferedReader br;
        private StringTokenizer st;

        FastScanner() {
            br = new BufferedReader(new InputStreamReader(System.in));
        }

        String next() throws IOException {
            while (st == null || !st.hasMoreTokens()) {
                String line = br.readLine();
                if (line == null) return null;
                st = new StringTokenizer(line);
            }
            return st.nextToken();
        }

        int nextInt() throws IOException {
            String tok = next();
            return tok == null ? 0 : Integer.parseInt(tok);
        }

        long nextLong() throws IOException {
            String tok = next();
            return tok == null ? 0L : Long.parseLong(tok);
        }
    }

    private static final class Edge {
        final int to;
        final long w;
        final int emergencyOnly;

        Edge(int to, long w, int emergencyOnly) {
            this.to = to;
            this.w = w;
            this.emergencyOnly = emergencyOnly;
        }
    }

    private static final class State {
        final long dist;
        final int v;
        final int used;

        State(long dist, int v, int used) {
            this.dist = dist;
            this.v = v;
            this.used = used;
        }
    }

    public static void main(String[] args) throws IOException {
        FastScanner sc = new FastScanner();

        String firstToken = sc.next();
        if (firstToken == null) return;

        int n = Integer.parseInt(firstToken);
        int m = sc.nextInt();
        int s = sc.nextInt();
        int t = sc.nextInt();
        long k = sc.nextLong();

        List<List<Edge>> adj = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }

        for (int i = 0; i < m; i++) {
            int a = sc.nextInt();
            int b = sc.nextInt();
            long w = sc.nextLong();
            int emergencyOnly = sc.nextInt();

            adj.get(a).add(new Edge(b, w, emergencyOnly));
        }

        final long INF = Long.MAX_VALUE / 4;

        long[] dist0 = new long[n + 1];
        long[] dist1 = new long[n + 1];

        Arrays.fill(dist0, INF);
        Arrays.fill(dist1, INF);

        PriorityQueue<State> pq = new PriorityQueue<>(
                Comparator.comparingLong(state -> state.dist)
        );

        dist0[s] = 0;
        pq.add(new State(0, s, 0));

        while (!pq.isEmpty()) {
            State cur = pq.poll();

            long best = (cur.used == 0)
                    ? dist0[cur.v]
                    : dist1[cur.v];

            if (cur.dist != best) continue;

            if (cur.v == t) {
                System.out.println(cur.dist);
                return;
            }

            for (Edge e : adj.get(cur.v)) {

                if (e.emergencyOnly == 0) {
                    long nd = cur.dist + e.w;

                    if (cur.used == 0) {
                        if (nd < dist0[e.to]) {
                            dist0[e.to] = nd;
                            pq.add(new State(nd, e.to, 0));
                        }
                    } else {
                        if (nd < dist1[e.to]) {
                            dist1[e.to] = nd;
                            pq.add(new State(nd, e.to, 1));
                        }
                    }

                } else if (cur.used == 0) {
                    long nd = cur.dist + e.w + k;

                    if (nd < dist1[e.to]) {
                        dist1[e.to] = nd;
                        pq.add(new State(nd, e.to, 1));
                    }
                }
            }
        }

        System.out.println(-1);
    }
}
