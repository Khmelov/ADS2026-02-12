package by.it.group551001.romanov.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Эвристика сжатия путей
        public int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Эвристика объединения по размеру поддерева
        public void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX == rootY) {
                return;
            }
            if (size[rootX] < size[rootY]) {
                int temp = rootX;
                rootX = rootY;
                rootY = temp;
            }
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        }

        public int getSize(int x) {
            return size[find(x)];
        }

        public boolean isRoot(int x) {
            return parent[x] == x;
        }
    }

    private static int stepIndex;
    private static int[] heights;
    private static int[] firstStepWithMaxHeight;
    private static DSU dsu;

    private static void solveHanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        solveHanoi(n - 1, from, aux, to);

        heights[from]--;
        heights[to]++;
        int maxHeight = Math.max(heights[0], Math.max(heights[1], heights[2]));

        if (firstStepWithMaxHeight[maxHeight] == -1) {
            firstStepWithMaxHeight[maxHeight] = stepIndex;
        } else {
            dsu.union(firstStepWithMaxHeight[maxHeight], stepIndex);
        }
        stepIndex++;

        solveHanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }

        int n = scanner.nextInt();
        if (n <= 0) {
            return;
        }

        int totalSteps = (1 << n) - 1;
        dsu = new DSU(totalSteps);
        heights = new int[]{n, 0, 0};
        stepIndex = 0;

        firstStepWithMaxHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithMaxHeight[i] = -1;
        }

        // Перенос N дисков со стержня A (0) на стержень B (1) через C (2)
        solveHanoi(n, 0, 1, 2);

        int[] clusterSizes = new int[n + 1];
        int clusterCount = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.isRoot(i)) {
                clusterSizes[clusterCount++] = dsu.getSize(i);
            }
        }

        // Сортировка по возрастанию на примитивном массиве (без коллекций)
        for (int i = 1; i < clusterCount; i++) {
            int key = clusterSizes[i];
            int j = i - 1;
            while (j >= 0 && clusterSizes[j] > key) {
                clusterSizes[j + 1] = clusterSizes[j];
                j--;
            }
            clusterSizes[j + 1] = key;
        }

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(clusterSizes[i]);
        }
        System.out.println(result);
    }
}