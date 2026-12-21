package by.bsuir.dsa.csv2026.gr510901.Семенов;

import java.io.*;
import java.util.*;

public class Solution {
    public static void main(String[] args) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        StringTokenizer header = new StringTokenizer(in.readLine());
        int n = Integer.parseInt(header.nextToken());
        int m = Integer.parseInt(header.nextToken());
        int target = Integer.parseInt(header.nextToken());

        long[] duration = new long[n + 1];
        StringTokenizer times = new StringTokenizer(in.readLine());
        List<List<Integer>> parents = new ArrayList<>();
        List<List<Integer>> children = new ArrayList<>();
        parents.add(new ArrayList<>());
        children.add(new ArrayList<>());
        for (int v = 1; v <= n; v++) {
            duration[v] = Long.parseLong(times.nextToken());
            parents.add(new ArrayList<>());
            children.add(new ArrayList<>());
        }
        for (int i = 0; i < m; i++) {
            StringTokenizer edge = new StringTokenizer(in.readLine());
            int u = Integer.parseInt(edge.nextToken());
            int v = Integer.parseInt(edge.nextToken());
            parents.get(v).add(u);
            children.get(u).add(v);
        }

        // Only prerequisites of the requested target can block the build.
        boolean[] needed = new boolean[n + 1];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(target);
        needed[target] = true;
        while (!queue.isEmpty()) {
            int v = queue.remove();
            for (int u : parents.get(v)) {
                if (!needed[u]) {
                    needed[u] = true;
                    queue.add(u);
                }
            }
        }

        int[] pending = new int[n + 1];
        long[] start = new long[n + 1];
        for (int v = 1; v <= n; v++) {
            if (needed[v]) {
                pending[v] = parents.get(v).size();
                if (pending[v] == 0) {
                    queue.add(v);
                }
            }
        }
        while (!queue.isEmpty()) {
            int u = queue.remove();
            long finish = start[u] + duration[u];
            if (u == target) {
                System.out.println(finish);
                return;
            }
            for (int v : children.get(u)) {
                if (!needed[v]) {
                    continue;
                }
                start[v] = Math.max(start[v], finish);
                if (--pending[v] == 0) {
                    queue.add(v);
                }
            }
        }
        System.out.println(-1);
    }
}
