package by.it.group510901.gur.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    static int[] parent;
    static int[] size;

    static int find(int i) {
        if (parent[i] == i) return i;
        return parent[i] = find(parent[i]);
    }

    static void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if (rootI != rootJ) {
            if (size[rootI] < size[rootJ]) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
            } else {
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }

    static void hanoi(int n, int from, int to, int aux, int[] heights, int[] firstStep, int[] stepCounter) {
        if (n == 0) return;

        hanoi(n - 1, from, aux, to, heights, firstStep, stepCounter);

        heights[from]--;
        heights[to]++;

        int maxH = Math.max(heights[0], Math.max(heights[1], heights[2]));
        int currentStep = stepCounter[0]++;

        if (firstStep[maxH] == -1) {
            firstStep[maxH] = currentStep;
        } else {
            union(currentStep, firstStep[maxH]);
        }

        hanoi(n - 1, aux, to, from, heights, firstStep, stepCounter);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int N = scanner.nextInt();

        int totalSteps = (1 << N) - 1;

        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        int[] firstStep = new int[N + 1];
        for (int i = 0; i <= N; i++) {
            firstStep[i] = -1;
        }

        int[] heights = new int[3];
        heights[0] = N; // Стержень A
        heights[1] = 0; // Стержень B
        heights[2] = 0; // Стержень C

        int[] stepCounter = new int[1];

        hanoi(N, 0, 1, 2, heights, firstStep, stepCounter);

        int[] clusterSizes = new int[N + 1];
        int count = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (find(i) == i) {
                clusterSizes[count++] = size[i];
            }
        }

        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (clusterSizes[j] > clusterSizes[j + 1]) {
                    int temp = clusterSizes[j];
                    clusterSizes[j] = clusterSizes[j + 1];
                    clusterSizes[j + 1] = temp;
                }
            }
        }

        for (int i = 0; i < count; i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(clusterSizes[i]);
        }
        System.out.println();
    }
}