package by.it.group551002.zolotenkov.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] first;
    private static final int[] height = new int[3];
    private static int step = 0;
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        int moves = (1 << n) - 1;

        parent = new int[moves];
        size = new int[moves];
        first = new int[n + 1];
        for (int i = 0; i < moves; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        for (int i = 0; i <= n; i++) first[i] = -1;

        step = 0;
        height[0] = n;
        height[1] = 0;
        height[2] = 0;
        solve(n, 0, 1, 2);


        int[] sizes = new int[n + 1];
        int groups = 0;
        for (int i = 0; i < moves; i++) {
            if (find(i) == i) sizes[groups++] = size[i];
        }


        for (int i = 1; i < groups; i++) {
            int key = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > key) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < groups; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }


    private static void solve(int k, int from, int to, int via) {
        if (k == 0) return;
        solve(k - 1, from, via, to);
        height[from]--;
        height[to]++;
        int max = Math.max(height[0], Math.max(height[1], height[2]));
        if (first[max] == -1) {
            first[max] = step;
        } else {
            union(step, first[max]);
        }
        step++;
        solve(k - 1, via, to, from);
    }

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {            // сжатие пути
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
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