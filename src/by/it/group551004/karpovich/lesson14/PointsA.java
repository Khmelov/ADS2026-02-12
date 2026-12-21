package by.it.group551004.karpovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    private static int[] parent;
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int d = scanner.nextInt();
        int n = scanner.nextInt();
        int[][] p = new int[n][3];
        for (int i = 0; i < n; i++) {
            p[i][0] = scanner.nextInt();
            p[i][1] = scanner.nextInt();
            p[i][2] = scanner.nextInt();
        }

        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        long d2 = (long) d * d;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long dx = p[i][0] - p[j][0];
                long dy = p[i][1] - p[j][1];
                long dz = p[i][2] - p[j][2];
                if (dx * dx + dy * dy + dz * dz < d2) {
                    union(i, j);
                }
            }
        }

        int[] sizes = new int[n];
        int cnt = 0;
        for (int i = 0; i < n; i++) {
            if (find(i) == i) sizes[cnt++] = size[i];
        }
        sizes = Arrays.copyOf(sizes, cnt);
        Arrays.sort(sizes);

        StringBuilder sb = new StringBuilder();
        for (int i = cnt - 1; i >= 0; i--) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }

    private static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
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