package by.it.group510902.ustinov.lesson14;

import java.util.Scanner;

// Ханойские башни (A -> B, C — вспомогательный стержень).
// Все шаги решения группируются в DSU по значению наибольшей высоты пирамид A, B, C.
// Коллекции не используются: только массивы.
// DSU с эвристиками:
//   1. объединение по размеру поддерева
//   2. сжатие путей (path compression)
public class StatesHanoiTowerC {
    private static int[] heights;
    private static int[] parent;
    private static int[] size;
    private static int[] firstStep;
    private static int step;

    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]); // сжатие пути (path compression)
        }
        return parent[x];
    }

    private static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return;
        }
        if (size[rootA] < size[rootB]) {
            parent[rootA] = rootB;
            size[rootB] += size[rootA];
        } else {
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    private static void solve(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        solve(n - 1, from, aux, to);

        // Переносим одно кольцо
        heights[from]--;
        heights[to]++;
        step++;

        int maxHeight = heights[0];
        if (heights[1] > maxHeight) {
            maxHeight = heights[1];
        }
        if (heights[2] > maxHeight) {
            maxHeight = heights[2];
        }

        if (firstStep[maxHeight] == -1) {
            firstStep[maxHeight] = step;
        } else {
            union(firstStep[maxHeight], step);
        }

        solve(n - 1, aux, to, from);
    }

    private static void quickSort(int[] a, int left, int right) {
        if (left >= right) {
            return;
        }
        int pivot = a[left + (right - left) / 2];
        int i = left;
        int j = right;
        while (i <= j) {
            while (a[i] < pivot) {
                i++;
            }
            while (a[j] > pivot) {
                j--;
            }
            if (i <= j) {
                int tmp = a[i];
                a[i] = a[j];
                a[j] = tmp;
                i++;
                j--;
            }
        }
        if (left < j) {
            quickSort(a, left, j);
        }
        if (i < right) {
            quickSort(a, i, right);
        }
    }

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        if (!in.hasNextInt()) {
            return;
        }
        int n = in.nextInt();
        if (n <= 0) {
            System.out.println();
            return;
        }

        int totalMoves = (1 << n) - 1;
        parent = new int[totalMoves];
        size = new int[totalMoves];
        firstStep = new int[n + 1];
        for (int i = 0; i < totalMoves; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        for (int i = 0; i <= n; i++) {
            firstStep[i] = -1;
        }

        heights = new int[]{n, 0, 0};
        step = -1;
        solve(n, 0, 1, 2);

        // Размеры компонент — по одному на каждую встретившуюся максимальную высоту
        int groupCount = 0;
        for (int i = 0; i <= n; i++) {
            if (firstStep[i] != -1) {
                groupCount++;
            }
        }

        int[] result = new int[groupCount];
        int index = 0;
        for (int i = 0; i <= n; i++) {
            if (firstStep[i] != -1) {
                result[index++] = size[find(firstStep[i])];
            }
        }

        quickSort(result, 0, result.length - 1);

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < result.length; i++) {
            if (i > 0) {
                output.append(' ');
            }
            output.append(result[i]);
        }
        System.out.println(output);
    }
}
