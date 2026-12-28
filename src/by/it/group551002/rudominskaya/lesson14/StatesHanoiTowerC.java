package by.it.group551002.rudominskaya.lesson14;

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

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int x, int y) {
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
    }

    static int[] heights = new int[3];
    static int[] firstStepWithMaxHeight;
    static int stepIndex = 0;
    static DSU dsu;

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
        firstStepWithMaxHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithMaxHeight[i] = -1;
        }

        heights[0] = n;
        heights[1] = 0;
        heights[2] = 0;
        stepIndex = 0;
        hanoi(n, 0, 1, 2);

        int[] result = new int[n + 1];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.find(i) == i) {
                result[count++] = dsu.size[i];
            }
        }

        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - 1 - i; j++) {
                if (result[j] > result[j + 1]) {
                    int temp = result[j];
                    result[j] = result[j + 1];
                    result[j + 1] = temp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(result[i]);
        }
        System.out.println(sb.toString());
    }

    static void hanoi(int k, int from, int to, int aux) {
        if (k == 0) {
            return;
        }
        hanoi(k - 1, from, aux, to);

        heights[from]--;
        heights[to]++;

        int maxH = heights[0];
        if (heights[1] > maxH) {
            maxH = heights[1];
        }
        if (heights[2] > maxH) {
            maxH = heights[2];
        }

        if (firstStepWithMaxHeight[maxH] == -1) {
            firstStepWithMaxHeight[maxH] = stepIndex;
        } else {
            dsu.union(firstStepWithMaxHeight[maxH], stepIndex);
        }
        stepIndex++;

        hanoi(k - 1, aux, to, from);
    }
}
