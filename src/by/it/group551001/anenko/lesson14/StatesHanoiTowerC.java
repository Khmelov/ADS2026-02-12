package by.it.group551001.anenko.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int v) {
            if (v == parent[v]) {
                return v;
            }
            return parent[v] = find(parent[v]);
        }

        void union(int a, int b) {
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

    private static int stepCounter = 0;

    private static void solveHanoi(int n, int from, int to, int aux, 
                                   int[] heights, DSU dsu, int[] maxHToFirstStep) {
        if (n == 0) {
            return;
        }

        solveHanoi(n - 1, from, aux, to, heights, dsu, maxHToFirstStep);

        heights[from]--;
        heights[to]++;

        int maxH = heights[0];
        if (heights[1] > maxH) maxH = heights[1];
        if (heights[2] > maxH) maxH = heights[2];

        if (maxHToFirstStep[maxH] == -1) {
            maxHToFirstStep[maxH] = stepCounter;
        } else {
            dsu.union(maxHToFirstStep[maxH], stepCounter);
        }

        stepCounter++;

        solveHanoi(n - 1, aux, to, from, heights, dsu, maxHToFirstStep);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }

        int n = scanner.nextInt();

        int totalSteps = (1 << n) - 1;

        DSU dsu = new DSU(totalSteps);

        int[] heights = new int[]{n, 0, 0};

        int[] maxHToFirstStep = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            maxHToFirstStep[i] = -1;
        }

        stepCounter = 0;
        solveHanoi(n, 0, 1, 2, heights, dsu, maxHToFirstStep);

        int[] result = new int[n + 1];
        int count = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (dsu.parent[i] == i) {
                result[count++] = dsu.size[i];
            }
        }

        for (int i = 1; i < count; i++) {
            int key = result[i];
            int j = i - 1;
            while (j >= 0 && result[j] > key) {
                result[j + 1] = result[j];
                j--;
            }
            result[j + 1] = key;
        }

        for (int i = 0; i < count; i++) {
            if (i > 0) {
                System.out.print(" ");
            }
            System.out.print(result[i]);
        }
        System.out.println();
    }
}