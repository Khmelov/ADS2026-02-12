package by.it.group551003.dobrolovich.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    static int[] parent;
    static int[] size;
    static int[] h;
    static int[] last;
    static int step;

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
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    static void move(int from, int to) {
        h[from]--;
        h[to]++;
        int m = Math.max(h[0], Math.max(h[1], h[2]));
        int cur = step++;
        parent[cur] = cur;
        size[cur] = 1;
        if (last[m] == -1) {
            last[m] = cur;
        } else {
            union(cur, last[m]);
        }
    }

    static void hanoi(int n, int from, int to, int via) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, via, to);
        move(from, to);
        hanoi(n - 1, via, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int total = (1 << n) - 1;
        step = 0;
        h = new int[3];
        parent = new int[total];
        size = new int[total];
        last = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            last[i] = -1;
        }
        h[0] = n;
        hanoi(n, 0, 1, 2);
        int[] res = new int[n + 1];
        int k = 0;
        for (int i = 0; i < total; i++) {
            if (find(i) == i) {
                res[k++] = size[i];
            }
        }
        for (int i = 1; i < k; i++) {
            int v = res[i];
            int j = i - 1;
            while (j >= 0 && res[j] > v) {
                res[j + 1] = res[j];
                j--;
            }
            res[j + 1] = v;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < k; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(res[i]);
        }
        System.out.println(sb);
    }
}