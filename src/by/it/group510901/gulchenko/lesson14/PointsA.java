package by.it.group510901.gulchenko.lesson14;

import java.util.*;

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

        int find(int vertex) {
            if (parent[vertex] != vertex) {
                parent[vertex] = find(parent[vertex]);
            }
            return parent[vertex];
        }

        void union(int first, int second) {
            int rootFirst = find(first);
            int rootSecond = find(second);

            if (rootFirst == rootSecond) {
                return;
            }

            if (size[rootFirst] < size[rootSecond]) {
                int temp = rootFirst;
                rootFirst = rootSecond;
                rootSecond = temp;
            }

            parent[rootSecond] = rootFirst;
            size[rootFirst] += size[rootSecond];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        double distance = scanner.nextDouble();
        int n = scanner.nextInt();

        int[][] points = new int[n][3];
        DSU dsu = new DSU(n);
        double distanceSquared = distance * distance;

        for (int i = 0; i < n; i++) {
            points[i][0] = scanner.nextInt();
            points[i][1] = scanner.nextInt();
            points[i][2] = scanner.nextInt();

            for (int j = 0; j < i; j++) {
                double dx = (double) points[i][0] - points[j][0];
                double dy = (double) points[i][1] - points[j][1];
                double dz = (double) points[i][2] - points[j][2];

                double squared = dx * dx + dy * dy + dz * dz;

                if (squared < distanceSquared) {
                    dsu.union(i, j);
                }
            }
        }

        List<Integer> clusterSizes = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        clusterSizes.sort(Collections.reverseOrder());

        StringJoiner output = new StringJoiner(" ");

        for (int size : clusterSizes) {
            output.add(String.valueOf(size));
        }

        System.out.println(output);
    }
}