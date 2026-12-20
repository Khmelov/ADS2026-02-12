package by.it.group551001.gaiduk.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] heights;
    private static int[] firstOfHeight;
    private static DSU dsu;
    private static int step;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        if (n <= 0) {
            System.out.println();
            return;
        }

        int totalSteps = (1 << n) - 1;

        heights = new int[3];
        heights[0] = n; // стержень A

        firstOfHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstOfHeight[i] = -1;
        }

        dsu = new DSU(totalSteps);
        step = 0;

        // Переносим пирамиду с A на B, используя C.
        hanoi(n, 0, 1, 2);

        int[] componentSizes = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            componentSizes[dsu.find(i)]++;
        }

        int[] result = new int[n + 1];
        int count = 0;

        for (int i = 0; i < totalSteps; i++) {
            if (componentSizes[i] > 0) {
                result[count++] = componentSizes[i];
            }
        }

        // Сортировка вставками по возрастанию.
        for (int i = 1; i < count; i++) {
            int key = result[i];
            int j = i - 1;

            while (j >= 0 && result[j] > key) {
                result[j + 1] = result[j];
                j--;
            }

            result[j + 1] = key;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(result[i]);
        }

        System.out.println(sb);
    }

    private static void hanoi(int n, int from, int to, int aux) {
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

        int currentStep = step;

        if (firstOfHeight[maxHeight] == -1) {
            firstOfHeight[maxHeight] = currentStep;
        } else {
            dsu.union(currentStep, firstOfHeight[maxHeight]);
        }

        step++;

        hanoi(n - 1, aux, to, from);
    }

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
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);

            if (a == b) {
                return;
            }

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