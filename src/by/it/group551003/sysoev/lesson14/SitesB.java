package by.it.group551003.sysoev.lesson14;

import java.util.*;

public class SitesB {
    static int[] parent, size;

    static int find(int v) {
        if (parent[v] != v)
            parent[v] = find(parent[v]);
        return parent[v];
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);

        if (a == b) return;

        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }

        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, Integer> sites = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();

            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] pair = line.split("\\s*\\+\\s*");

            int a = sites.computeIfAbsent(pair[0], k -> sites.size());
            int b = sites.computeIfAbsent(pair[1], k -> sites.size());

            edges.add(new int[]{a, b});
        }

        int n = sites.size();
        parent = new int[n];
        size = new int[n];

        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int[] edge : edges)
            union(edge[0], edge[1]);

        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (parent[i] == i)
                result.add(size[i]);
        }

        result.sort(Collections.reverseOrder());

        StringBuilder out = new StringBuilder();

        for (int s : result) {
            if (out.length() > 0) out.append(" ");
            out.append(s);
        }

        System.out.println(out);
    }
}