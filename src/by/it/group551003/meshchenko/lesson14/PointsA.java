package by.it.group551003.meshchenko.lesson14;

import java.util.*;

public class PointsA {

    private static final boolean DESCENDING = true;

    private static int[] parent;
    private static int[] size;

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
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        double d = in.nextDouble();
        int n = in.nextInt();

        double[] x = new double[n], y = new double[n], z = new double[n];
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            x[i] = in.nextDouble();
            y[i] = in.nextDouble();
            z[i] = in.nextDouble();
            parent[i] = i;
            size[i] = 1;
        }

        double d2 = d * d;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = x[i] - x[j], dy = y[i] - y[j], dz = z[i] - z[j];
                if (dx * dx + dy * dy + dz * dz < d2) {
                    union(i, j);
                }
            }
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) sizes.add(size[i]);
        }
        sizes.sort(DESCENDING ? Collections.reverseOrder() : Comparator.naturalOrder());

        StringBuilder sb = new StringBuilder();
        for (int s : sizes) sb.append(s).append(' ');
        System.out.println(sb.toString().trim());
    }
}