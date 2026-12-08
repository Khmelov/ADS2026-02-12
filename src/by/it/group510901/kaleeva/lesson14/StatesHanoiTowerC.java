package by.it.group510901.kaleeva.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    // DSU на обычных массивах с двумя эвристиками: по размеру поддерева и сжатием пути.
    private static class DSU {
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

        // Поиск корня с сокращением пути.
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединение двух поддеревьев с присоединением меньшего к большему.
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                if (size[rootA] < size[rootB]) {
                    parent[rootA] = rootB;
                    size[rootB] += size[rootA];
                } else {
                    parent[rootB] = rootA;
                    size[rootA] += size[rootB];
                }
            }
        }
    }

    // Поля для отслеживания высот стержней, номера текущего шага и группировки по максимальной высоте.
    private static int[] heights;          // Текущее количество дисков на стержнях: 0-A, 1-B, 2-C
    private static int stepIndex;          // Счётчик шагов (от 0 до 2^N - 2)
    private static int[] firstStepWithMax; // Запоминает индекс первого шага с каждой максимальной высотой
    private static DSU dsu;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();

        // Всего ходов в Ханойских башнях ровно 2^N - 1 (стартовое состояние не считаем).
        int totalSteps = (1 << n) - 1;
        dsu = new DSU(totalSteps);
        heights = new int[]{n, 0, 0};
        stepIndex = 0;

        // Массив хранит номер первого шага для каждой возможной максимальной высоты (от 1 до N).
        firstStepWithMax = new int[n + 1];
        for (int i = 0; i <= n; i++) {
            firstStepWithMax[i] = -1;
        }

        // Запускаем перенос пирамиды из N колец со стержня A (0) на стержень B (1) через C (2).
        solveHanoi(n, 0, 1, 2);

        // Собираем размеры получившихся поддеревьев в обычный массив.
        int[] result = new int[n + 1];
        int count = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.find(i) == i) {
                result[count++] = dsu.size[i];
            }
        }

        // Сортируем размеры по возрастанию вручную (простым пузырьком), так как коллекциями пользоваться нельзя.
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (result[j] > result[j + 1]) {
                    int temp = result[j];
                    result[j] = result[j + 1];
                    result[j + 1] = temp;
                }
            }
        }

        // Выводим размеры через пробел.
        for (int i = 0; i < count; i++) {
            System.out.print(result[i] + (i == count - 1 ? "" : " "));
        }
        System.out.println();
    }

    // Рекурсивный алгоритм Ханойских башен: переносит count дисков со стержня from на стержень to.
    private static void solveHanoi(int count, int from, int to, int aux) {
        if (count == 0) {
            return;
        }
        solveHanoi(count - 1, from, aux, to);

        // Делаем один ход: убираем диск с одного стержня, кладём на другой и считаем максимальную высоту.
        heights[from]--;
        heights[to]++;
        int maxH = Math.max(heights[0], Math.max(heights[1], heights[2]));

        // Группируем текущий шаг с предыдущими шагами, у которых была такая же максимальная высота.
        if (firstStepWithMax[maxH] == -1) {
            firstStepWithMax[maxH] = stepIndex;
        } else {
            dsu.union(firstStepWithMax[maxH], stepIndex);
        }
        stepIndex++;

        solveHanoi(count - 1, aux, to, from);
    }
}