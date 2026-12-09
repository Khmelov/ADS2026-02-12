package by.it.group510901.tsimoshenko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] parent, size;
    static int[] h = new int[3];
    static int[] firstOfHeight;
    static int step = 0;

    static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {  // сокращение пути
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) return;
        if (size[a] < size[b]) { int t = a; a = b; b = t; } // по размеру
        parent[b] = a;
        size[a] += size[b];
    }

    static void hanoi(int n, int from, int to, int via) {
        if (n == 0) return;
        hanoi(n - 1, from, via, to);
        h[from]--;
        h[to]++;
        int cur = step++;
        int max = Math.max(h[0], Math.max(h[1], h[2]));
        if (firstOfHeight[max] == -1) firstOfHeight[max] = cur;
        else union(firstOfHeight[max], cur);

        hanoi(n - 1, via, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        int total = (1 << n) - 1;
        parent = new int[total];
        size = new int[total];
        for (int i = 0; i < total; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        firstOfHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) firstOfHeight[i] = -1;

        h[0] = n;
        hanoi(n, 0, 1, 2);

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
}