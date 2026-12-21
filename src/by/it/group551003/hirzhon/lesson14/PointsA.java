package by.it.group551003.hirzhon.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    private static final class DisjointSet {
        private final int[] parent;
        private final int[] compSize;

        DisjointSet(int n) {
            parent = new int[n];
            compSize = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                compSize[i] = 1;
            }
        }

        int root(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        void merge(int a, int b) {
            int ra = root(a);
            int rb = root(b);
            if (ra == rb) return;
            if (compSize[ra] < compSize[rb]) {
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent[rb] = ra;
            compSize[ra] += compSize[rb];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        long maxDist = scanner.nextInt();
        int n = scanner.nextInt();

        int[] xs = new int[n];
        int[] ys = new int[n];
        int[] zs = new int[n];
        for (int i = 0; i < n; i++) {
            xs[i] = scanner.nextInt();
            ys[i] = scanner.nextInt();
            zs[i] = scanner.nextInt();
        }

        long distSqLimit = maxDist * maxDist;
        DisjointSet dsu = new DisjointSet(n);

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long dx = xs[i] - xs[j];
                long dy = ys[i] - ys[j];
                long dz = zs[i] - zs[j];
                if (dx * dx + dy * dy + dz * dz < distSqLimit) dsu.merge(i, j);
            }
        }

        int[] clusterSizes = new int[n];
        int clusters = 0;
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) clusterSizes[clusters++] = dsu.compSize[i];
        }

        Arrays.sort(clusterSizes, 0, clusters);
        StringBuilder out = new StringBuilder();
        for (int i = clusters - 1; i >= 0; i--) {
            if (out.length() > 0) out.append(' ');
            out.append(clusterSizes[i]);
        }
        System.out.println(out);
    }
}
