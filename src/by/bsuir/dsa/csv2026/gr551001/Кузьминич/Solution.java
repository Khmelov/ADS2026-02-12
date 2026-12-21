package by.bsuir.dsa.csv2026.gr551001.Кузьминич;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.PriorityQueue;

public class Solution {

    static class Edge {
        int to;
        long weight;

        Edge(int to, long weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    static class State {
        int vertex;
        long distance;

        State(int vertex, long distance) {
            this.vertex = vertex;
            this.distance = distance;
        }
    }

    static class FastScanner {
        private final byte[] data;
        private int pos = 0;

        FastScanner(String input) {
            data = input.getBytes(StandardCharsets.UTF_8);
        }

        long nextLong() {
            while (pos < data.length && data[pos] <= ' ') pos++;
            if (pos >= data.length) return 0;
            int sign = 1;
            if (data[pos] == '-') {
                sign = -1;
                pos++;
            }
            long value = 0;
            while (pos < data.length && data[pos] > ' ') {
                value = value * 10 + (data[pos] - '0');
                pos++;
            }
            return sign * value;
        }

        int nextInt() {
            return (int) nextLong();
        }
    }

    static String solve(String input) {
        FastScanner fs = new FastScanner(input);
        int n = fs.nextInt();
        int m = fs.nextInt();

        @SuppressWarnings("unchecked")
        ArrayList<Edge>[] graph = new ArrayList[n + 1];
        for (int i = 1; i <= n; i++) graph[i] = new ArrayList<>();

        for (int i = 0; i < m; i++) {
            int u = fs.nextInt();
            int v = fs.nextInt();
            long w = fs.nextLong();
            graph[u].add(new Edge(v, w));
            graph[v].add(new Edge(u, w));
        }
        int source = fs.nextInt();
        int target = fs.nextInt();

        final long INF = Long.MAX_VALUE / 4;
        long[] dist = new long[n + 1];
        Arrays.fill(dist, INF);
        dist[source] = 0;

        PriorityQueue<State> pq = new PriorityQueue<>(
                (a, b) -> Long.compare(a.distance, b.distance)
        );
        pq.add(new State(source, 0));

        while (!pq.isEmpty()) {
            State current = pq.poll();
            int u = current.vertex;
            if (current.distance != dist[u]) continue;
            if (u == target) break;
            for (Edge edge : graph[u]) {
                long candidate = current.distance + edge.weight;
                if (candidate < dist[edge.to]) {
                    dist[edge.to] = candidate;
                    pq.add(new State(edge.to, candidate));
                }
            }
        }

        return dist[target] == INF ? "-1" : Long.toString(dist[target]);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(solve(new String(System.in.readAllBytes(), StandardCharsets.UTF_8)));
    }
}
