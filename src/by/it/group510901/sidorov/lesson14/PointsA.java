package by.it.group510901.sidorov.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    // DSU с эвристикой по размеру и сжатием путей
    static class DSU {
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

        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]]; // Сжатие путей
                x = parent[x];
            }
            return x;
        }

        void union(int a, int b) {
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

        int sizeOf(int x) {
            return size[find(x)];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int d = sc.nextInt();
        int n = sc.nextInt();

        int[] x = new int[n];
        int[] y = new int[n];
        int[] z = new int[n];
        for (int i = 0; i < n; i++) {
            x[i] = sc.nextInt();
            y[i] = sc.nextInt();
            z[i] = sc.nextInt();
        }

        DSU dsu = new DSU(n);

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dist = Math.hypot(Math.hypot(x[i] - x[j], y[i] - y[j]), z[i] - z[j]);
                // Расстояние в [0, D) -> строго меньше D
                if (dist < d) {
                    dsu.union(i, j);
                }
            }
        }

        // Размеры кластеров (по одному на корень)
        int[] sizes = new int[n];
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                sizes[count++] = dsu.sizeOf(i);
            }
        }

        int[] result = Arrays.copyOf(sizes, count);
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = result.length - 1; i >= 0; i--) {
            sb.append(result[i]);
            if (i > 0) sb.append(' ');
        }
        System.out.println(sb);
    }
}