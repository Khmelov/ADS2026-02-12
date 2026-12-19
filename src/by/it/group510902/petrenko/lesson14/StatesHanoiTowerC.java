package by.it.group510902.petrenko.lesson14;
import java.util.Scanner;
public class StatesHanoiTowerC {
    static int[] parent;
    static int[] size;
    // Поиск корня
    static int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent[i]);
    }
    // Объединение по размеру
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
    static int stepCounter;
    static int[] firstStepHeight;
    // Рекурсивный алгоритм Ханойской башни
    static void hanoi(int n, int from, int to, int aux, int[] sizes) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to, sizes);
        sizes[from]--;
        sizes[to]++;
        // Обработка текущего шага для DSU
        int maxHeight = Math.max(sizes[0], Math.max(sizes[1], sizes[2]));
        if (firstStepHeight[maxHeight] == -1) {
            firstStepHeight[maxHeight] = stepCounter;
        } else {
            union(stepCounter, firstStepHeight[maxHeight]);
        }
        stepCounter++;
        hanoi(n - 1, aux, to, from, sizes);
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int N = scanner.nextInt();
        int totalSteps = (1 << N) - 1;
        // Сброс статических переменных
        stepCounter = 0;
        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        firstStepHeight = new int[N + 1];
        for (int i = 0; i <= N; i++) {
            firstStepHeight[i] = -1;
        }
        // Запуск алгоритма
        int[] sizes = new int[3];
        sizes[0] = N;
        hanoi(N, 0, 1, 2, sizes);
        // Подсчет размеров кластеров
        int[] clusterSizes = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            clusterSizes[find(i)]++;
        }
        int[] realSizes = new int[totalSteps];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (clusterSizes[i] > 0) {
                realSizes[count++] = clusterSizes[i];
            }
        }
        // Сортировка по возрастанию
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (realSizes[j] > realSizes[j + 1]) {
                    int temp = realSizes[j];
                    realSizes[j] = realSizes[j + 1];
                    realSizes[j + 1] = temp;
                }
            }
        }
        // Вывод результата
        for (int i = 0; i < count; i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(realSizes[i]);
        }
        System.out.println();
        scanner.close();
    }
}