package by.it.group551004.karpovich.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] last;
    private static int[] heights;
    private static int step;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        int total = (1 << n) - 1;
        parent = new int[total];
        size = new int[total];
        last = new int[n + 1];
        heights = new int[3];
        step = 0;
        for (int i = 0; i <= n; i++) last[i] = -1;
        for (int i = 0; i < total; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        heights[0] = n;
        solve(n, 0, 1, 2);

        int[] sizes = new int[n + 1];
        int cnt = 0;
        for (int i = 0; i < total; i++) {
            if (find(i) == i) sizes[cnt++] = size[i];
        }

        for (int i = 1; i < cnt; i++) {
            int v = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > v) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = v;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cnt; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }

    private static void solve(int n, int from, int to, int via) {
        if (n == 0) return;
        solve(n - 1, from, via, to);
        heights[from]--;
        heights[to]++;
        int max = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (last[max] != -1) union(last[max], step);
        last[max] = step;
        step++;
        solve(n - 1, via, to, from);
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