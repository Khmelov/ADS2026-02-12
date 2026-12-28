package by.bsuir.dsa.csv2026.gr551003.Мещенко;

import java.io.*;
import java.util.*;

public class Solution {
    public static void main(String[] args) throws IOException {
        StreamTokenizer in = new StreamTokenizer(new InputStreamReader(System.in));
        int n = next(in), m = next(in), g = next(in), start = next(in);
        long[] dist = new long[n + 1]; // минимальное гарантированное время из состояния
        Arrays.fill(dist, Long.MAX_VALUE);
        PriorityQueue<long[]> queue = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
        for (int i = 0; i < g; i++) {
            int s = next(in);
            dist[s] = 0;
            queue.add(new long[]{0, s});
        }
        int[] from = new int[m], cost = new int[m], left = new int[m];
        int[][] out = new int[m][];
        List<List<Integer>> usedBy = new ArrayList<>();
        for (int v = 0; v <= n; v++) usedBy.add(new ArrayList<>());
        for (int j = 0; j < m; j++) {
            from[j] = next(in);
            cost[j] = next(in);
            out[j] = new int[left[j] = next(in)];
            for (int i = 0; i < out[j].length; i++) usedBy.get(out[j][i] = next(in)).add(j);
        }
        boolean[] done = new boolean[n + 1];
        while (!queue.isEmpty()) {
            long[] top = queue.poll();
            int v = (int) top[1];
            if (done[v]) continue;
            done[v] = true;
            for (int j : usedBy.get(v)) {
                // v закрыт последним, значит это худший исход действия j
                if (--left[j] == 0 && top[0] + cost[j] < dist[from[j]]) {
                    dist[from[j]] = top[0] + cost[j];
                    queue.add(new long[]{dist[from[j]], from[j]});
                }
            }
        }
        if (dist[start] == Long.MAX_VALUE) System.out.println(-1);
        else if (dist[start] == 0) System.out.println("0 0");
        else for (int j = 0; j < m; j++) {
            long worst = 0;
            for (int v : out[j]) worst = Math.max(worst, dist[v]);
            if (from[j] == start && left[j] == 0 && worst + cost[j] == dist[start]) {
                System.out.println(dist[start] + " " + (j + 1));
                break;
            }
        }
    }

    static int next(StreamTokenizer in) throws IOException {
        in.nextToken();
        return (int) in.nval;
    }
}