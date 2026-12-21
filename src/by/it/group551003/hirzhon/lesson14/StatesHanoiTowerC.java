package by.it.group551003.hirzhon.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] parent;
    private static int[] treeSize;
    private static int[] rodHeight;
    private static int[] bucketHead;
    private static int moveCursor;

    private static int findRoot(int v) {
        int root = v;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[v] != root) {
            int next = parent[v];
            parent[v] = root;
            v = next;
        }
        return root;
    }

    private static void unionBySize(int a, int b) {
        int ra = findRoot(a);
        int rb = findRoot(b);
        if (ra == rb) return;
        if (treeSize[ra] < treeSize[rb]) {
            int swap = ra;
            ra = rb;
            rb = swap;
        }
        parent[rb] = ra;
        treeSize[ra] += treeSize[rb];
    }

    private static void moveTower(int disks, int from, int to, int aux) {
        if (disks == 0) return;
        moveTower(disks - 1, from, aux, to);

        rodHeight[from]--;
        rodHeight[to]++;
        int peak = rodHeight[0];
        if (rodHeight[1] > peak) peak = rodHeight[1];
        if (rodHeight[2] > peak) peak = rodHeight[2];

        int stepId = moveCursor++;
        parent[stepId] = stepId;
        treeSize[stepId] = 1;
        if (bucketHead[peak] == -1) {
            bucketHead[peak] = stepId;
        } else {
            unionBySize(bucketHead[peak], stepId);
        }

        moveTower(disks - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();
        if (n <= 0) return;

        int totalSteps = (1 << n) - 1;
        parent = new int[totalSteps];
        treeSize = new int[totalSteps];
        rodHeight = new int[]{n, 0, 0};
        bucketHead = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            bucketHead[i] = -1;
        }
        moveCursor = 0;

        moveTower(n, 0, 1, 2);

        int[] resultSizes = new int[n + 1];
        int found = 0;
        for (int h = 1; h <= n; h++) {
            if (bucketHead[h] != -1) resultSizes[found++] = treeSize[findRoot(bucketHead[h])];
        }

        for (int i = 1; i < found; i++) {
            int key = resultSizes[i];
            int j = i - 1;
            while (j >= 0 && resultSizes[j] > key) {
                resultSizes[j + 1] = resultSizes[j];
                j--;
            }
            resultSizes[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < found; i++) {
            if (i > 0) sb.append(' ');
            sb.append(resultSizes[i]);
        }
        System.out.println(sb);
    }
}
