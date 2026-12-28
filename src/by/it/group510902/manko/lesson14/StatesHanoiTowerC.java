package by.it.group510902.manko.lesson14;

import java.util.*;

public class StatesHanoiTowerC {
    static int[] parent, sz;
    static int N;
    static int[][] rods;
    static int[] top;
    static int[] maxHeight;   // max(hA,hB,hC) после каждого шага
    static int steps;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        a = find(a); b = find(b);
        if (a == b) return;
        if (sz[a] < sz[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        sz[a] += sz[b];
    }

    static void hanoi(int n, int from, int to, int via) {
        if (n == 0) return;
        hanoi(n - 1, from, via, to);
        move(from, to);
        hanoi(n - 1, via, to, from);
    }

    static void move(int from, int to) {
        int disk = rods[from][top[from] - 1];
        top[from]--;
        rods[to][top[to]] = disk;
        top[to]++;

        maxHeight[steps++] = Math.max(top[0], Math.max(top[1], top[2]));
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        N = sc.nextInt();

        int total = (1 << N) - 1;
        maxHeight = new int[total];
        steps = 0;

        rods = new int[3][N];
        top = new int[3];
        for (int i = 0; i < N; i++) rods[0][i] = N - i;
        top[0] = N;

        hanoi(N, 0, 1, 2);

        parent = new int[total];
        sz = new int[total];
        for (int i = 0; i < total; i++) { parent[i] = i; sz[i] = 1; }

        Integer[] idx = new Integer[total];
        for (int i = 0; i < total; i++) idx[i] = i;
        Arrays.sort(idx, (a, b) -> Integer.compare(maxHeight[a], maxHeight[b]));

        for (int i = 1; i < total; i++) {
            int a = idx[i - 1], b = idx[i];
            if (maxHeight[a] == maxHeight[b]) union(a, b);
        }

        int[] ans = new int[total];
        int cnt = 0;
        for (int i = 0; i < total; i++) {
            if (find(i) == i) ans[cnt++] = sz[i];
        }
        Arrays.sort(ans, 0, cnt);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}