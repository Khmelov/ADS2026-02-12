package by.it.group510902.yaskel.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[x] != root) { // сокращение пути
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) {
                return;
            }
            if (size[ra] < size[rb]) { // по размеру
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
        }

        int[] clusterSizes() {
            int[] tmp = new int[parent.length];
            int count = 0;
            for (int i = 0; i < parent.length; i++) {
                if (find(i) == i) {
                    tmp[count++] = size[i];
                }
            }
            return Arrays.copyOf(tmp, count);
        }
    }

    private static class Point {
        final double x, y, z;

        Point(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        double distSq(Point o) {
            double dx = x - o.x;
            double dy = y - o.y;
            double dz = z - o.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        double d = sc.nextDouble();
        int n = sc.nextInt();

        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            points[i] = new Point(sc.nextDouble(), sc.nextDouble(), sc.nextDouble());
        }

        DSU dsu = new DSU(n);
        double d2 = d * d;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (points[i].distSq(points[j]) < d2) {
                    dsu.union(i, j);
                }
            }
        }

        int[] result = dsu.clusterSizes();
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = result.length - 1; i >= 0; i--) {
            sb.append(result[i]);
            if (i > 0) {
                sb.append(' ');
            }
        }
        System.out.println(sb);
    }
}