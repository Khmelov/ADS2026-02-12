package by.it.group551003.sysoev.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    static int[] parent, size, first;
    static int[] height = new int[3];
    static int step;

    static int find(int v) {
        if (parent[v] != v)
            parent[v] = find(parent[v]);
        return parent[v];
    }

    static void union(int a, int b) {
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

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;

        hanoi(n - 1, from, aux, to);

        height[from]--;
        height[to]++;

        int current = ++step;
        parent[current] = current;
        size[current] = 1;

        int max = Math.max(height[0],
                Math.max(height[1], height[2]));

        if (first[max] == -1)
            first[max] = current;
        else
            union(current, first[max]);

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        step = 0;
        height[0] = n;
        height[1] = 0;
        height[2] = 0;

        int moves = (int) ((1L << n) - 1);

        parent = new int[moves + 1];
        size = new int[moves + 1];
        first = new int[n + 1];

        for (int i = 0; i <= n; i++)
            first[i] = -1;

        hanoi(n, 0, 1, 2);

        int[] result = new int[n + 1];
        int count = 0;

        for (int i = 1; i <= moves; i++) {
            if (find(i) == i)
                result[count++] = size[i];
        }

        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                if (result[i] > result[j]) {
                    int t = result[i];
                    result[i] = result[j];
                    result[j] = t;
                }
            }
        }

        for (int i = 0; i < count; i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result[i]);
        }
        System.out.println();
    }
}