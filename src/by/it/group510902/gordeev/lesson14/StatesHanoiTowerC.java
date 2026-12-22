package by.it.group510902.gordeev.lesson14;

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

        public int find(int v) {
            if (v == parent[v]) {
                return v;
            }
            return parent[v] = find(parent[v]);
        }

        public void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                if (size[rootA] < size[rootB]) {
                    int temp = rootA;
                    rootA = rootB;
                    rootB = temp;
                }
                parent[rootB] = rootA;
                size[rootA] += size[rootB];
            }
        }
    }

    private static int stepIndex = 0;
    private static int[] heights;
    private static int[] firstStepWithHeight;
    private static DSU dsu;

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

        firstStepWithHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithHeight[i] = -1;
        }

        stepIndex = 0;
        solveHanoi(n, 0, 1, 2);

        int[] clusterSizes = new int[n + 1];
        int clusterCount = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.find(i) == i) {
                clusterSizes[clusterCount++] = dsu.size[i];
            }
        }

        for (int i = 1; i < clusterCount; i++) {
            int key = clusterSizes[i];
            int j = i - 1;
            while (j >= 0 && clusterSizes[j] > key) {
                clusterSizes[j + 1] = clusterSizes[j];
                j--;
            }
            clusterSizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb);
    }

    private static void solveHanoi(int count, int from, int to, int aux) {
        if (count == 0) {
            return;
        }

        solveHanoi(count - 1, from, aux, to);

        heights[from]--;
        heights[to]++;

        int maxHeight = Math.max(heights[0], Math.max(heights[1], heights[2]));
        if (firstStepWithHeight[maxHeight] == -1) {
            firstStepWithHeight[maxHeight] = stepIndex;
        } else {
            dsu.union(firstStepWithHeight[maxHeight], stepIndex);
        }
        stepIndex++;

        solveHanoi(count - 1, aux, to, from);
    }
}