package by.it.group551003.stupakov.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static int[] parent;
    static int[] size;
    static int[] last;
    static int[] h;
    static int cnt;

    static int find(int x) {
        if (parent[x] != x)
            parent[x] = find(parent[x]);
        return parent[x];
    }

    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb)
            return;
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    static void move(int n, int from, int to, int via) {
        if (n == 0)
            return;
        move(n - 1, from, via, to);

        h[from]--;
        h[to]++;
        int max = Math.max(h[0], Math.max(h[1], h[2]));
        int idx = cnt++;
        parent[idx] = idx;
        size[idx] = 1;
        if (last[max] != -1)
            union(idx, last[max]);
        last[max] = idx;

        move(n - 1, via, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        int steps = (1 << n) - 1;
        parent = new int[steps];
        size = new int[steps];
        last = new int[n + 1];
        for (int i = 0; i <= n; i++)
            last[i] = -1;
        h = new int[3];
        h[0] = n;
        cnt = 0;

        move(n, 0, 1, 2);

        int[] sizes = new int[n + 1];
        int k = 0;
        for (int i = 0; i < steps; i++)
            if (find(i) == i)
                sizes[k++] = size[i];

        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k - 1 - i; j++) {
                if (sizes[j] > sizes[j + 1]) {
                    int tmp = sizes[j];
                    sizes[j] = sizes[j + 1];
                    sizes[j + 1] = tmp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < k; i++)
            sb.append(sizes[i]).append(" ");
        System.out.println(sb.toString().trim());
    }
}