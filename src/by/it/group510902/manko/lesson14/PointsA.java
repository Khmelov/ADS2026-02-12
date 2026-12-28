package by.it.group510902.manko.lesson14;

import java.util.*;

public class PointsA {
    static int[] parent, rank, size;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (rank[a] < rank[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
        if (rank[a] == rank[b]) rank[a]++;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int D = sc.nextInt();
        int N = sc.nextInt();

        int[][] pts = new int[N][3];
        for (int i = 0; i < N; i++) {
            pts[i][0] = sc.nextInt();
            pts[i][1] = sc.nextInt();
            pts[i][2] = sc.nextInt();
        }

        parent = new int[N];
        rank = new int[N];
        size = new int[N];
        for (int i = 0; i < N; i++) { parent[i] = i; size[i] = 1; }

        long d2 = (long) D * D;
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                long dx = pts[i][0] - pts[j][0];
                long dy = pts[i][1] - pts[j][1];
                long dz = pts[i][2] - pts[j][2];
                if (dx * dx + dy * dy + dz * dz < d2) {
                    union(i, j);
                }
            }
        }

        int[] ans = new int[N];
        int cnt = 0;
        for (int i = 0; i < N; i++) {
            if (find(i) == i) ans[cnt++] = size[i];
        }
        Arrays.sort(ans, 0, cnt);

        for (int i = 0; i < cnt / 2; i++) {
            int t = ans[i];
            ans[i] = ans[cnt - 1 - i];
            ans[cnt - 1 - i] = t;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}