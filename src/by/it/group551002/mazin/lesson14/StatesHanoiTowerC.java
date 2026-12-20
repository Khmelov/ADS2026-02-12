package by.it.group551002.mazin.lesson14;

import java.util.Arrays;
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
            a = find(a);
            b = find(b);
            if (a != b) {
                if (size[a] < size[b]) {
                    int temp = a;
                    a = b;
                    b = temp;
                }
                parent[b] = a;
                size[a] += size[b];
            }
        }
    }

    static int[] heights;
    static int[] firstStepWithMaxHeight;
    static DSU dsu;
    static int stepIndex;

    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to);

        heights[from]--;
        heights[to]++;

        int maxHeight = heights[0];
        if (heights[1] > maxHeight) {
            maxHeight = heights[1];
        }
        if (heights[2] > maxHeight) {
            maxHeight = heights[2];
        }

        if (firstStepWithMaxHeight[maxHeight] == -1) {
            firstStepWithMaxHeight[maxHeight] = stepIndex;
        } else {
            dsu.union(firstStepWithMaxHeight[maxHeight], stepIndex);
        }
        stepIndex++;

        hanoi(n - 1, aux, to, from);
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
        stepIndex = 0;

        heights = new int[]{n, 0, 0};

        firstStepWithMaxHeight = new int[n + 1];
        Arrays.fill(firstStepWithMaxHeight, -1);

        hanoi(n, 0, 1, 2);

        int[] clusterSizes = new int[n + 1];
        int clusterCount = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (dsu.find(i) == i) {
                clusterSizes[clusterCount++] = dsu.size[i];
            }
        }

        Arrays.sort(clusterSizes, 0, clusterCount);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterCount; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb);
    }
}
