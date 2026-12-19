package by.it.group551004.kondratova.lesson14;

import java.util.Scanner;

public class PointsA {

    static int[] parent, sz;

    static int find(int x) {
        if (parent[x] != x) parent[x] = find(parent[x]);
        return parent[x];
    }

    static void union(int a, int b) {
        int ra = find(a), rb = find(b);
        if (ra == rb) return;
        if (sz[ra] < sz[rb]) { int t = ra; ra = rb; rb = t; }
        parent[rb] = ra;
        sz[ra] += sz[rb];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        double D = sc.nextDouble();
        int N = sc.nextInt();

        double[] x = new double[N], y = new double[N], z = new double[N];
        for (int i = 0; i < N; i++) {
            x[i] = sc.nextDouble();
            y[i] = sc.nextDouble();
            z[i] = sc.nextDouble();
        }
        sc.close();

        parent = new int[N];
        sz = new int[N];
        for (int i = 0; i < N; i++) { parent[i] = i; sz[i] = 1; }

        double D2 = D * D;
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = x[i] - x[j], dy = y[i] - y[j], dz = z[i] - z[j];
                if (dx*dx + dy*dy + dz*dz < D2) union(i, j);
            }
        }

        int[] sizes = new int[N];
        int cnt = 0;
        for (int i = 0; i < N; i++) {
            if (find(i) == i) sizes[cnt++] = sz[i];
        }
        // сортировка по УБЫВАНИЮ (тест требует 60 2 1)
        for (int i = 1; i < cnt; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] < key) { sizes[j + 1] = sizes[j]; j--; }
            sizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}