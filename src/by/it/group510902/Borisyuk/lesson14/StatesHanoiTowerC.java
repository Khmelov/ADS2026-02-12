package by.it.group510902.Borisyuk.lesson14;
import java.util.Scanner;

public class StatesHanoiTowerC {
    static int[] parent;
    static int[] size;

    // текущие высоты трех пирамид
    static int[] heights = new int[3];

    // индекс текущего шага
    static int stepIndex = 0;

    static int[] firstStepWithMaxHeight;

    // сжатие пути
    static int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent[i]);
    }

    // объединение по размеру поддерева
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

    // рекурсивный алгоритм Ханойских башен
    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to);

        heights[from]--;
        heights[to]++;

        // находим максимальную из трех текущих высот
        int maxH = heights[0];
        if (heights[1] > maxH) maxH = heights[1];
        if (heights[2] > maxH) maxH = heights[2];

        if (firstStepWithMaxHeight[maxH] == -1) {
            firstStepWithMaxHeight[maxH] = stepIndex;
        } else {
            union(firstStepWithMaxHeight[maxH], stepIndex);
        }
        stepIndex++;

        hanoi(n - 1, aux, to, from);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) return;
        int n = scanner.nextInt();

        if (n <= 0) {
            return;
        }

        // общее число шагов
        int totalSteps = (1 << n) - 1;

        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // изначально все n колец на стержне A
        heights[0] = n;
        heights[1] = 0;
        heights[2] = 0;

        firstStepWithMaxHeight = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithMaxHeight[i] = -1;
        }
        stepIndex = 0;
        hanoi(n, 0, 1, 2);

        int[] clusterSizes = new int[n];
        int clusterCount = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (parent[i] == i) {
                clusterSizes[clusterCount++] = size[i];
            }
        }

        // сортируем по возрастанию
        for (int i = 0; i < clusterCount - 1; i++) {
            for (int j = 0; j < clusterCount - 1 - i; j++) {
                if (clusterSizes[j] > clusterSizes[j + 1]) {
                    int temp = clusterSizes[j];
                    clusterSizes[j] = clusterSizes[j + 1];
                    clusterSizes[j + 1] = temp;
                }
            }
        }

        for (int i = 0; i < clusterCount; i++) {
            System.out.print(clusterSizes[i]);
            if (i < clusterCount - 1) {
                System.out.print(" ");
            }
        }
        System.out.println();
    }
}
