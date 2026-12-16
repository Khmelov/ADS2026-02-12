package by.it.group510901.kachur.lesson01.lesson14;

import java.util.*;

public class PointsA {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;
            if (size[a] < size[b]) {
                int t = a; a = b; b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        double D = sc.nextDouble();
        int N = sc.nextInt();

        long[][] p = new long[N][3];
        for (int i = 0; i < N; i++) {
            p[i][0] = sc.nextLong();
            p[i][1] = sc.nextLong();
            p[i][2] = sc.nextLong();
        }

        DSU dsu = new DSU(N);

        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = p[i][0] - p[j][0];
                double dy = p[i][1] - p[j][1];
                double dz = p[i][2] - p[j][2];
                double dist = Math.hypot(Math.hypot(dx, dy), dz);
                if (dist < D) {
                    dsu.union(i, j);
                }
            }
        }

        Map<Integer, Integer> counts = new HashMap<>();
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i);
            counts.put(root, counts.getOrDefault(root, 0) + 1);
        }

        List<Integer> sizes = new ArrayList<>(counts.values());

        sizes.sort((a, b) -> b - a);

        StringBuilder sb = new StringBuilder();
        for (int s : sizes) {
            sb.append(s).append(' ');
        }
        System.out.println(sb.toString().trim());
    }
}