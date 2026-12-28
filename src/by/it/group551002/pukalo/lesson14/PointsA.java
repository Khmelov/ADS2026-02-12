package by.it.group551002.pukalo.lesson14;

import java.util.*;

public class PointsA {
    static class DSU {
        int[] parent, rank, size;
        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) { parent[i] = i; size[i] = 1; }
        }
        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }
        void union(int a, int b) {
            a = find(a); b = find(b);
            if (a == b) return;
            if (rank[a] < rank[b]) { int t = a; a = b; b = t; }
            parent[b] = a;
            size[a] += size[b];
            if (rank[a] == rank[b]) rank[a]++;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int distance = sc.nextInt();
        int n = sc.nextInt();
        int[][] pts = new int[n][3];
        for (int i = 0; i < n; i++) {
            pts[i][0] = sc.nextInt();
            pts[i][1] = sc.nextInt();
            pts[i][2] = sc.nextInt();
        }

        DSU dsu = new DSU(n);
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dist = Math.hypot(
                        Math.hypot(pts[i][0] - pts[j][0], pts[i][1] - pts[j][1]),
                        pts[i][2] - pts[j][2]);
                if (dist < distance) dsu.union(i, j);
            }
        }

        // Собираем размеры кластеров
        Map<Integer, Integer> clusters = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            clusters.put(root, clusters.getOrDefault(root, 0) + 1);
        }

        // По убыванию
        List<Integer> sizes = new ArrayList<>(clusters.values());
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int s : sizes) sb.append(s).append(' ');
        System.out.println(sb.toString().trim());
    }
}