package by.it.group551004.fedoruk.lesson14;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.StringJoiner;

public class PointsA {

    private static class Dsu {
        private final int[] parent;
        private final int[] size;

        Dsu(int count) {
            parent = new int[count];
            size = new int[count];
            for (int i = 0; i < count; i++) {
                parent[i] = i;
                size[i] = 1;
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

        List<Integer> clusterSizes() {
            List<Integer> sizes = new ArrayList<>();
            for (int i = 0; i < parent.length; i++) {
                if (parent[i] == i) {
                    sizes.add(size[i]);
                }
            }
            return sizes;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int distance = scanner.nextInt();
        int count = scanner.nextInt();

        int[][] points = new int[count][3];
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < 3; j++) {
                points[i][j] = scanner.nextInt();
            }
        }

        Dsu dsu = new Dsu(count);
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < i; j++) {
                if (distanceBetween(points[i], points[j]) < distance) {
                    dsu.union(i, j);
                }
            }
        }

        List<Integer> sizes = dsu.clusterSizes();
        sizes.sort(Comparator.reverseOrder());

        StringJoiner out = new StringJoiner(" ");
        for (int size : sizes) {
            out.add(String.valueOf(size));
        }
        System.out.println(out);
    }

    private static double distanceBetween(int[] a, int[] b) {
        return Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]);
    }
}
