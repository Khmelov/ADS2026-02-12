package by.it.group551001.bolbas.lesson14;

import java.util.*;

public class PointsA {

    static class DSU {
        int[] parent, rank, size;

        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int x, int y) {
            int rx = find(x), ry = find(y);
            if (rx == ry) return;
            if (rank[rx] < rank[ry]) {
                parent[rx] = ry;
                size[ry] += size[rx];
            } else if (rank[rx] > rank[ry]) {
                parent[ry] = rx;
                size[rx] += size[ry];
            } else {
                parent[ry] = rx;
                size[rx] += size[ry];
                rank[rx]++;
            }
        }
    }

    static class Point {
        long x, y, z;
        Point(long x, long y, long z) { this.x = x; this.y = y; this.z = z; }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        long D = scanner.nextLong();
        int N = scanner.nextInt();

        Point[] points = new Point[N];
        for (int i = 0; i < N; i++) {
            long x = scanner.nextLong();
            long y = scanner.nextLong();
            long z = scanner.nextLong();
            points[i] = new Point(x, y, z);
        }

        DSU dsu = new DSU(N);

        // Квадрат допустимого расстояния
        long D2 = D * D;

        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                long dx = points[i].x - points[j].x;
                long dy = points[i].y - points[j].y;
                long dz = points[i].z - points[j].z;
                long dist2 = dx * dx + dy * dy + dz * dz;

                if (dist2 < D2) {
                    dsu.union(i, j);
                }
            }
        }

        Map<Integer, Integer> countByRoot = new HashMap<>();
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i);
            countByRoot.merge(root, 1, Integer::sum);
        }

        List<Integer> sizes = new ArrayList<>(countByRoot.values());
        sizes.sort(Collections.reverseOrder()); // по убыванию

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}
