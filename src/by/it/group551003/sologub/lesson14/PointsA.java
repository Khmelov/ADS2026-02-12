package by.it.group551003.sologub.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class PointsA {


    private static class Point3D {
        double x, y, z;
        Point3D(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
        double distanceTo(Point3D other) {
            double dx = this.x - other.x;
            double dy = this.y - other.y;
            double dz = this.z - other.z;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }


    private static class DSU {
        int[] parent;

        DSU(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
            }
        }

        int find(int x) {
            while (parent[x] != x) {
                x = parent[x];
            }
            return x;
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                parent[rootB] = rootA;
            }
        }


        List<Integer> getComponentSizes() {
            List<Integer> sizes = new ArrayList<>();
            int[] count = new int[parent.length];

            for (int i = 0; i < parent.length; i++) {
                int root = find(i);
                count[root]++;
            }

            for (int i = 0; i < count.length; i++) {
                if (count[i] > 0) {
                    sizes.add(count[i]);
                }
            }
            sizes.sort(Collections.reverseOrder());
            return sizes;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        double maxDistance = scanner.nextDouble();
        int n = scanner.nextInt();

        List<Point3D> points = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double x = scanner.nextDouble();
            double y = scanner.nextDouble();
            double z = scanner.nextDouble();
            points.add(new Point3D(x, y, z));
        }
        scanner.close();

        DSU dsu = new DSU(n);

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                if (points.get(i).distanceTo(points.get(j)) < maxDistance) {
                    dsu.union(i, j);
                }
            }
        }

        List<Integer> sizes = dsu.getComponentSizes();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(sizes.get(i));
        }
        System.out.println();
    }
}