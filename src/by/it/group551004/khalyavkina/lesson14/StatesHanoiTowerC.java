package lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {
    private static class DSU {
        final int[] parent, size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
        }

        void makeSet(int x) {
            parent[x] = x;
            size[x] = 1;
        }

        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;
            if (size[a] < size[b]) {
                int t = a; a = b; b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    private final DSU dsu;
    private final int[] heights;
    private final int[] first;
    private int step;

    private StatesHanoiTowerC(int n) {
        dsu = new DSU((1 << n) - 1);
        heights = new int[]{n, 0, 0};
        first = new int[n + 1];
        Arrays.fill(first, -1);
    }

    private void move(int from, int to) {
        heights[from]--;
        heights[to]++;
        int max = Math.max(heights[0], Math.max(heights[1], heights[2]));
        int current = step++;
        dsu.makeSet(current);
        if (first[max] == -1) first[max] = current;
        else dsu.union(first[max], current);
    }

    private void hanoi(int n, int from, int to, int aux) {
        if (n == 0) return;
        hanoi(n - 1, from, aux, to);
        move(from, to);
        hanoi(n - 1, aux, to, from);
    }

    private void printSizes() {
        int[] result = new int[first.length];
        int count = 0;
        for (int index : first) {
            if (index != -1) result[count++] = dsu.size[dsu.find(index)];
        }
        Arrays.sort(result, 0, count);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) out.append(' ');
            out.append(result[i]);
        }
        System.out.println(out);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        StatesHanoiTowerC solver = new StatesHanoiTowerC(n);
        solver.hanoi(n, 0, 1, 2);
        solver.printSizes();
    }
}
// StatesHanoiTowerC: