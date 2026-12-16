package by.it.group551004.fedoruk.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class StatesHanoiTowerC {

    private static class Dsu {
        private final int[] parent;
        private final int[] size;

        Dsu(int count) {
            parent = new int[count];
            size = new int[count];
            for (int i = 0; i < count; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[x] != root) {
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }

        int rootSize(int x) {
            return size[find(x)];
        }
    }

    private static class Tower {
        private final int[] heights = new int[3];
        private final int[] lastStepOfMaxHeight;
        private final Dsu dsu;
        private int step = 0;

        Tower(int rings, Dsu dsu) {
            this.dsu = dsu;
            heights[0] = rings;
            lastStepOfMaxHeight = new int[rings + 1];
            Arrays.fill(lastStepOfMaxHeight, -1);
        }

        void solve(int rings, int from, int to, int via) {
            if (rings == 0) {
                return;
            }
            solve(rings - 1, from, via, to);
            heights[from]--;
            heights[to]++;
            registerStep();
            solve(rings - 1, via, to, from);
        }

        private void registerStep() {
            int maxHeight = Math.max(heights[0], Math.max(heights[1], heights[2]));
            if (lastStepOfMaxHeight[maxHeight] >= 0) {
                dsu.union(lastStepOfMaxHeight[maxHeight], step);
            }
            lastStepOfMaxHeight[maxHeight] = step;
            step++;
        }
    }

    public static void main(String[] args) {
        int rings = new Scanner(System.in).nextInt();
        int steps = (1 << rings) - 1;

        Dsu dsu = new Dsu(steps);
        new Tower(rings, dsu).solve(rings, 0, 1, 2);

        int[] sizes = new int[rings];
        int count = 0;
        for (int i = 0; i < steps; i++) {
            if (dsu.find(i) == i) {
                sizes[count++] = dsu.rootSize(i);
            }
        }
        Arrays.sort(sizes, 0, count);

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(sizes[i]);
        }
        System.out.println(out);
    }
}
