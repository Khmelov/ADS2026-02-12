package by.it.group510902.shimul.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class PointsA {

    static class Point {
        final double x;
        final double y;
        final double z;

        Point(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        double distanceSqTo(Point other) {
            double dx = this.x - other.x;
            double dy = this.y - other.y;
            double dz = this.z - other.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    static class DSU {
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
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }

            if (size[rootA] < size[rootB]) {
                parent[rootA] = rootB;
                size[rootB] += size[rootA];
            } else {
                parent[rootB] = rootA;
                size[rootA] += size[rootB];
            }
        }

        List<Integer> getClusterSizes() {
            List<Integer> sizes = new ArrayList<>();
            for (int i = 0; i < parent.length; i++) {
                if (parent[i] == i) {
                    sizes.add(size[i]);
                }
            }
            sizes.sort(Collections.reverseOrder());
            return sizes;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.ROOT);

        if (!scanner.hasNext()) {
            return;
        }
        double maxDistance = Double.parseDouble(scanner.next().replace(',', '.'));
        double maxDistanceSq = maxDistance * maxDistance;

        int n = Integer.parseInt(scanner.next());

        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            double x = Double.parseDouble(scanner.next().replace(',', '.'));
            double y = Double.parseDouble(scanner.next().replace(',', '.'));
            double z = Double.parseDouble(scanner.next().replace(',', '.'));
            points[i] = new Point(x, y, z);
        }

        DSU dsu = new DSU(n);

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (points[i].distanceSqTo(points[j]) < maxDistanceSq) {
                    dsu.union(i, j);
                }
            }
        }

        List<Integer> clusterSizes = dsu.getClusterSizes();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                System.out.print(" ");
            }
            System.out.print(clusterSizes.get(i));
        }
        System.out.println();

        scanner.close();
    }
}