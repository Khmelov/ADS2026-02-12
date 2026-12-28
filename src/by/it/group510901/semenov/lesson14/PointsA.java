package by.it.group510901.semenov.lesson14;

import java.util.Scanner;

public class PointsA {
    static class DSU {
        int[] p, sz;
        DSU(int n) {
            p = new int[n];
            sz = new int[n];
            for (int i = 0; i < n; i++) { p[i] = i; sz[i] = 1; }
        }
        int find(int x) {
            if (p[x] != x) p[x] = find(p[x]);
            return p[x];
        }
        void union(int a, int b) {
            a = find(a); b = find(b);
            if (a == b) return;
            if (sz[a] < sz[b]) { int t = a; a = b; b = t; }
            p[b] = a;
            sz[a] += sz[b];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextDouble()) return;
        double D = sc.nextDouble();
        int N = sc.nextInt();

        double[] x = new double[N];
        double[] y = new double[N];
        double[] z = new double[N];
        for (int i = 0; i < N; i++) {
            x[i] = sc.nextDouble();
            y[i] = sc.nextDouble();
            z[i] = sc.nextDouble();
        }

        DSU dsu = new DSU(N);
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = x[i] - x[j];
                double dy = y[i] - y[j];
                double dz = z[i] - z[j];
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist < D) {
                    dsu.union(i, j);
                }
            }
        }

        int[] cnt = new int[N];
        for (int i = 0; i < N; i++) cnt[dsu.find(i)]++;

        int[] sizes = new int[N];
        int k = 0;
        for (int i = 0; i < N; i++) if (cnt[i] > 0) sizes[k++] = cnt[i];

        // сортировка ПО УБЫВАНИЮ
        for (int i = 0; i < k - 1; i++)
            for (int j = 0; j < k - 1 - i; j++)
                if (sizes[j] < sizes[j + 1]) {
                    int t = sizes[j]; sizes[j] = sizes[j + 1]; sizes[j + 1] = t;
                }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < k; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb.toString());
    }
}