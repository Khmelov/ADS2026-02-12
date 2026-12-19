package by.it.group551001.gaiduk.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class PointsA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        double[][] points = new double[n][3];
        for (int i = 0; i < n; i++) {
            points[i][0] = scanner.nextDouble();
            points[i][1] = scanner.nextDouble();
            points[i][2] = scanner.nextDouble();
        }

        DSU dsu = new DSU(n);
        double d2 = d * d;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];

                double distanceSquared = dx * dx + dy * dy + dz * dz;

                // [0, D): строго меньше D
                if (distanceSquared < d2) {
                    dsu.union(i, j);
                }
            }
        }

        int[] clusterSizes = new int[n];
        for (int i = 0; i < n; i++) {
            clusterSizes[dsu.find(i)]++;
        }

        List<Integer> result = new ArrayList<>();
        for (int size : clusterSizes) {
            if (size > 0) {
                result.add(size);
            }
        }

        // Ожидается порядок УБЫВАНИЯ
        Collections.sort(result, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(result.get(i));
        }

        System.out.println(sb);
    }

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
                int temp = a;
                a = b;
                b = temp;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }
}