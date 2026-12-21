package by.bsuir.dsa.csv2026.gr510901.Кушнеревич;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class Solution {

    public static void main(String[] args) throws IOException {
        BufferedReader input = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer[] tokens = { new StringTokenizer("") };

        int n = nextInt(input, tokens);
        int m = nextInt(input, tokens);
        int rootCount = nextInt(input, tokens);
        int suspect = nextInt(input, tokens);

        int[] size = new int[n + 1];
        for (int i = 1; i <= n; i++) {
            size[i] = nextInt(input, tokens);
        }

        int[] roots = new int[rootCount];
        for (int i = 0; i < rootCount; i++) {
            roots[i] = nextInt(input, tokens);
        }

        List<List<Integer>> graph = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) {
            graph.add(new ArrayList<>());
        }
        for (int i = 0; i < m; i++) {
            int from = nextInt(input, tokens);
            int to = nextInt(input, tokens);
            graph.get(from).add(to);
        }

        System.out.println(retainedBytes(graph, size, roots, suspect));
    }

    private static int nextInt(BufferedReader input, StringTokenizer[] tokens) throws IOException {
        while (!tokens[0].hasMoreTokens()) {
            String line = input.readLine();
            if (line == null) {
                throw new IOException("Unexpected end of input");
            }
            tokens[0] = new StringTokenizer(line);
        }
        return Integer.parseInt(tokens[0].nextToken());
    }

    public static long retainedBytes(List<List<Integer>> graph, int[] size,
                                     int[] roots, int suspect) {
        boolean[] before = reachable(graph, roots, 0);
        boolean[] after = reachable(graph, roots, suspect);
        long released = 0;
        for (int i = 1; i < size.length; i++) {
            if (before[i] && !after[i]) {
                released += size[i];
            }
        }
        return released;
    }

    private static boolean[] reachable(List<List<Integer>> graph, int[] roots, int blocked) {
        boolean[] seen = new boolean[graph.size()];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int root : roots) {
            seen[root] = true;
            queue.addLast(root);
        }
        while (!queue.isEmpty()) {
            int u = queue.removeFirst();
            for (int v : graph.get(u)) {
                if (v != blocked && !seen[v]) {
                    seen[v] = true;
                    queue.addLast(v);
                }
            }
        }
        return seen;
    }
}