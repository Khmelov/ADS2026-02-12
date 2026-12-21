package by.it.group510901.pshanichny.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int stepIndex;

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

        // Эвристика 2: сжатие пути (path compression)
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Эвристика 1: объединение по размеру поддерева (union by size)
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
    }

    private static void hanoi(int disks, int from, int to, int aux,
                              int[] heights, int[] firstStepByMaxHeight, DSU dsu) {
        if (disks == 0) {
            return;
        }
        // 1. Переносим (disks - 1) верхних колец на вспомогательный стержень
        hanoi(disks - 1, from, aux, to, heights, firstStepByMaxHeight, dsu);

        // 2. Переносим нижнее кольцо с from на to и фиксируем состояние шага
        heights[from]--;
        heights[to]++;

        int maxHeight = heights[0];
        if (heights[1] > maxHeight) {
            maxHeight = heights[1];
        }
        if (heights[2] > maxHeight) {
            maxHeight = heights[2];
        }

        int currentStep = stepIndex++;
        if (firstStepByMaxHeight[maxHeight] == -1) {
            firstStepByMaxHeight[maxHeight] = currentStep;
        } else {
            dsu.union(firstStepByMaxHeight[maxHeight], currentStep);
        }

        // 3. Переносим (disks - 1) колец со вспомогательного стержня на целевой
        hanoi(disks - 1, aux, to, from, heights, firstStepByMaxHeight, dsu);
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

        // Всего шагов в оптимальном решении: 2^N - 1
        int totalSteps = (1 << n) - 1;
        DSU dsu = new DSU(totalSteps);

        // Высоты стержней: 0 — A, 1 — B, 2 — C
        int[] heights = {n, 0, 0};

        // Запоминаем индекс первого шага для каждой возможной максимальной высоты (1..N)
        int[] firstStepByMaxHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepByMaxHeight[i] = -1;
        }

        // Сбрасываем счётчик шагов на случай нескольких запусков main в автотестах
        stepIndex = 0;
        hanoi(n, 0, 1, 2, heights, firstStepByMaxHeight, dsu);

        // Собираем размеры итоговых поддеревьев (только по корням DSU)
        int[] clusterSizes = new int[n + 1];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes[count++] = dsu.size[i];
            }
        }

        // Сортировка вставками по возрастанию (без коллекций и Arrays.sort)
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
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(clusterSizes[i]);
        }
        System.out.println(sb);
    }
}