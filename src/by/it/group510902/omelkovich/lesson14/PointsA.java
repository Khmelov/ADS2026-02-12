package by.it.group510902.omelkovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    private static int[] parent;
    private static int[] size;

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) {
            int t = ra;
            ra = rb;
            rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        double[][] p = new double[n][3];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < 3; j++) {
                p[i][j] = scanner.nextDouble();
            }
        }

        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        double d2 = d * d;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = p[i][0] - p[j][0];
                double dy = p[i][1] - p[j][1];
                double dz = p[i][2] - p[j][2];
                if (dx * dx + dy * dy + dz * dz < d2) {
                    union(i, j);
                }
            }
        }

        int count = 0;
        int[] sizes = new int[n];
        for (int i = 0; i < n; i++) {
            if (find(i) == i) sizes[count++] = size[i];
        }
        int[] result = Arrays.copyOf(sizes, count);
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = result.length - 1; i >= 0; i--) {
            if (i < result.length - 1) sb.append(' ');
            sb.append(result[i]);
        }
        System.out.println(sb);
    }
}
