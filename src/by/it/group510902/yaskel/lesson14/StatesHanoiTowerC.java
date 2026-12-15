package by.it.group510902.yaskel.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[x] != root) { // сокращение пути
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb) {
                return;
            }
            if (size[ra] < size[rb]) { // по размеру
                int tmp = ra;
                ra = rb;
                rb = tmp;
            }
            parent[rb] = ra;
            size[ra] += size[rb];
        }

        int[] clusterSizes() {
            int[] tmp = new int[parent.length];
            int count = 0;
            for (int i = 0; i < parent.length; i++) {
                if (find(i) == i) {
                    tmp[count++] = size[i];
                }
            }
            return Arrays.copyOf(tmp, count);
        }
    }

    // решатель: хранит высоты стержней, DSU по шагам и первый шаг для каждой максимальной высоты
    private static class Solver {
        private final int[] height = new int[3];
        private final int[] first;
        private final DSU dsu;
        private int steps = 0;

        Solver(int n) {
            height[0] = n;
            first = new int[n + 1];
            Arrays.fill(first, -1);
            dsu = new DSU((1 << n) - 1);
        }

        void move(int n, int from, int to, int via) {
            if (n == 0) {
                return;
            }
            move(n - 1, from, via, to);
            height[from]--;
            height[to]++;
            recordStep();
            move(n - 1, via, to, from);
        }

        private void recordStep() {
            int max = Math.max(height[0], Math.max(height[1], height[2]));
            int idx = steps++;
            if (first[max] == -1) {
                first[max] = idx;
            } else {
                dsu.union(idx, first[max]);
            }
        }

        int[] clusterSizes() {
            return dsu.clusterSizes();
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();

        Solver solver = new Solver(n);
        solver.move(n, 0, 1, 2);

        int[] result = solver.clusterSizes();
        Arrays.sort(result);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(result[i]);
        }
        System.out.println(sb);
    }
}