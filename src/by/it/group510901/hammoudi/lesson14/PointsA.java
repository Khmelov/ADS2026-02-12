package by.it.group510901.hammoudi.lesson14;

import java.util.*;

public class PointsA {

    static class DSU {
        private final int[] parent;
        private final int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n];

            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        public int find(int v) {
            if (parent[v] != v) {
                parent[v] = find(parent[v]);
            }
            return parent[v];
        }

        public void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if (rootA == rootB) {
                return;
            }

            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    static class Point {
        long x;
        long y;
        long z;

        Point(long x, long y, long z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        long distanceSquared(Point other) {
            long dx = x - other.x;
            long dy = y - other.y;
            long dz = z - other.z;

            return dx * dx + dy * dy + dz * dz;
        }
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
        long dSquared = D * D;

        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                if (points[i].distanceSquared(points[j]) < dSquared) {
                    dsu.union(i, j);
                }
            }
        }

        Map<Integer, Integer> clusterSizes = new HashMap<>();

        for (int i = 0; i < N; i++) {
            int root = dsu.find(i);
            clusterSizes.put(root,
                    clusterSizes.getOrDefault(root, 0) + 1);
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values());

        sizes.sort(Collections.reverseOrder());

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                result.append(" ");
            }
            result.append(sizes.get(i));
        }

        System.out.println(result);

        scanner.close();
    }
}