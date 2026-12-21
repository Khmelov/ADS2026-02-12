package by.it.group551002.zolotenkov.lesson14;

import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

public class PointsA {

    private static int[] parent;
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        scanner.useLocale(Locale.US);

        double d = scanner.nextDouble();
        int n = scanner.nextInt();
        double[][] p = new double[n][3];
        for (int i = 0; i < n; i++) {
            p[i][0] = scanner.nextDouble();
            p[i][1] = scanner.nextDouble();
            p[i][2] = scanner.nextDouble();
        }

        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        double limit = d * d;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = p[i][0] - p[j][0];
                double dy = p[i][1] - p[j][1];
                double dz = p[i][2] - p[j][2];
                if (dx * dx + dy * dy + dz * dz < limit) {
                    union(i, j);
                }
            }
        }

        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) sizes[count++] = size[i];
        }
        sizes = Arrays.copyOf(sizes, count);
        Arrays.sort(sizes);

        StringBuilder sb = new StringBuilder();

        for (int i = count - 1; i >= 0; i--) {
            sb.append(sizes[i]);
            if (i > 0) sb.append(' ');
        }
        System.out.println(sb);
    }

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }
}