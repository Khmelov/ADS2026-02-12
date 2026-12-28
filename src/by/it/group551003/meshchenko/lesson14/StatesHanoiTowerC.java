package by.it.group551003.meshchenko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] size;
    private static int[] height = new int[3];
    private static int[] lastStepWithMax;
    private static int step;

    private static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {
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
        if (size[a] < size[b]) { int t = a; a = b; b = t; }
        parent[b] = a;
        size[a] += size[b];
    }

    private static void hanoi(int n, int from, int to, int via) {
        if (n == 0) return;
        hanoi(n - 1, from, via, to);
        move(from, to);
        hanoi(n - 1, via, to, from);
    }

    private static void move(int from, int to) {
        height[from]--;
        height[to]++;

        int max = Math.max(height[0], Math.max(height[1], height[2]));
        int current = step++;

        if (lastStepWithMax[max] != -1) {
            union(current, lastStepWithMax[max]);
        }
        lastStepWithMax[max] = current;
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();

        step = 0;
        height[0] = n;
        height[1] = 0;
        height[2] = 0;

        int steps = (1 << n) - 1;
        parent = new int[steps];
        size = new int[steps];
        for (int i = 0; i < steps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        lastStepWithMax = new int[n + 1];
        for (int i = 0; i <= n; i++) lastStepWithMax[i] = -1;

        hanoi(n, 0, 1, 2);

        int[] result = new int[n];
        int count = 0;
        for (int i = 0; i < steps; i++) {
            if (parent[i] == i) result[count++] = size[i];
        }

        for (int i = 1; i < count; i++) {
            int v = result[i], j = i - 1;
            while (j >= 0 && result[j] > v) {
                result[j + 1] = result[j];
                j--;
            }
            result[j + 1] = v;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(' ');
            sb.append(result[i]);
        }
        System.out.println(sb);
    }
}