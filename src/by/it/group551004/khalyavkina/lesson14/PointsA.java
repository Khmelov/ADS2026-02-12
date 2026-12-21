package lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {
    private static class DSU {
        final int[] parent, size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;
            if (size[a] < size[b]) {
                int t = a; a = b; b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int d = sc.nextInt();
        int n = sc.nextInt();
        int[][] points = new int[n][3];
        DSU dsu = new DSU(n);

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < 3; j++) points[i][j] = sc.nextInt();
            for (int j = 0; j < i; j++) {
                double dx = (double) points[i][0] - points[j][0];
                double dy = (double) points[i][1] - points[j][1];
                double dz = (double) points[i][2] - points[j][2];
                if (Math.hypot(Math.hypot(dx, dy), dz) < d) {
                    dsu.union(i, j);
                }
            }
        }

        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) sizes[count++] = dsu.size[i];
        }
        Arrays.sort(sizes, 0, count);
        StringBuilder out = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) {
            if (out.length() > 0) out.append(' ');
            out.append(sizes[i]);
        }
        System.out.println(out);
    }
}
// объединяю близко расположенные точки в группы