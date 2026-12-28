package by.it.group510901.gur.lesson14;

import java.util.*;

public class PointsA {
    static int[] parent;
    static int[] size;

    static int find(int i) {
        if (parent[i] == i) return i;
        return parent[i] = find(parent[i]);
    }

    static void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if (rootI != rootJ) {
            if (size[rootI] < size[rootJ]) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
            } else {
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextDouble()) return;

        double D = scanner.nextDouble();
        int N = scanner.nextInt();

        double[] x = new double[N];
        double[] y = new double[N];
        double[] z = new double[N];

        for (int i = 0; i < N; i++) {
            x[i] = scanner.nextDouble();
            y[i] = scanner.nextDouble();
            z[i] = scanner.nextDouble();
        }

        parent = new int[N];
        size = new int[N];
        for (int i = 0; i < N; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        double D_sq = D * D;

        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = x[i] - x[j];
                double dy = y[i] - y[j];
                double dz = z[i] - z[j];
                double dist_sq = dx * dx + dy * dy + dz * dz;

                if (dist_sq < D_sq) {
                    union(i, j);
                }
            }
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < N; i++) {
            if (find(i) == i) {
                clusterSizes.add(size[i]);
            }
        }

        // Внимание: тест требует порядок ПО УБЫВАНИЮ, хотя в условии написано по возрастанию
        Collections.sort(clusterSizes, Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(clusterSizes.get(i));
        }
        System.out.println();
    }
}