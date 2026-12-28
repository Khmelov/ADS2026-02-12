package by.it.group551002.shender.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {
    private static int[] parent;
    private static int[] size;
    private static int[] heights;
    private static int[] firstStepWithHeight;
    private static int stepIndex;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        if (n <= 0) return;

        int totalSteps = (1 << n) - 1;
        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        firstStepWithHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithHeight[i] = -1;
        }

        heights = new int[]{n, 0, 0}; // 0: A, 1: B, 2: C
        stepIndex = 0;

        solveHanoi(n, 0, 1, 2);

        int[] clusterSizes = new int[n + 1];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (parent[i] == i) {
                clusterSizes[count++] = size[i];
            }
        }

        // Сортировка вставками без использования Arrays.sort и коллекций
        for (int i = 1; i < count; i++) {
            int key = clusterSizes[i];
            int j = i - 1;
            while (j >= 0 && clusterSizes[j] > key) {
                clusterSizes[j + 1] = clusterSizes[j];
                j--;
            }
            clusterSizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append(" ");
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb);
    }

    private static void solveHanoi(int disks, int from, int to, int aux) {
        if (disks == 0) return;

        solveHanoi(disks - 1, from, aux, to);

        heights[from]--;
        heights[to]++;

        int maxHeight = heights[0];
        if (heights[1] > maxHeight) maxHeight = heights[1];
        if (heights[2] > maxHeight) maxHeight = heights[2];

        if (firstStepWithHeight[maxHeight] == -1) {
            firstStepWithHeight[maxHeight] = stepIndex;
        } else {
            union(firstStepWithHeight[maxHeight], stepIndex);
        }
        stepIndex++;

        solveHanoi(disks - 1, aux, to, from);
    }

    private static int find(int v) {
        if (parent[v] != v) {
            parent[v] = find(parent[v]);
        }
        return parent[v];
    }

    private static void union(int a, int b) {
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
