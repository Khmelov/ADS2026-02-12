package by.it.group510902.shimul.lesson14;

import java.util.Scanner;

public class StatesHanoiTowerC {

    private static int[] rodA;
    private static int[] rodB;
    private static int[] rodC;
    private static int hA;
    private static int hB;
    private static int hC;

    private static int[] stepMaxHeight;
    private static int stepIndex = 0;

    static class DSU {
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

        // Поиск корня с эвристикой сокращения (сжатия) пути
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединение поддеревьев с эвристикой по размеру поддерева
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

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextInt()) {
            return;
        }
        int n = scanner.nextInt();
        if (n <= 0) {
            return;
        }

        // Стартовое состояние: все N колец на стержне A
        rodA = new int[n];
        rodB = new int[n];
        rodC = new int[n];
        hA = n;
        hB = 0;
        hC = 0;
        for (int i = 0; i < n; i++) {
            rodA[i] = n - i;
        }

        int totalMoves = (1 << n) - 1;
        stepMaxHeight = new int[totalMoves];
        stepIndex = 0;

        // Перенос с A на B с использованием C как вспомогательного
        hanoi(n, 'A', 'B', 'C');

        DSU dsu = new DSU(totalMoves);

        // Запоминаем первый индекс шага для каждой возможной максимальной высоты (от 0 до n)
        int[] firstStepForHeight = new int[n + 1];
        for (int h = 0; h <= n; h++) {
            firstStepForHeight[h] = -1;
        }

        for (int i = 0; i < totalMoves; i++) {
            int maxH = stepMaxHeight[i];
            if (firstStepForHeight[maxH] == -1) {
                firstStepForHeight[maxH] = i;
            } else {
                dsu.union(firstStepForHeight[maxH], i);
            }
        }

        // Собираем размеры получившихся поддеревьев (корней DSU)
        int[] componentSizes = new int[totalMoves];
        int componentCount = 0;
        for (int i = 0; i < totalMoves; i++) {
            if (dsu.find(i) == i) {
                componentSizes[componentCount++] = dsu.size[i];
            }
        }

        // Сортировка размеров по возрастанию без использования коллекций
        for (int i = 0; i < componentCount - 1; i++) {
            for (int j = 0; j < componentCount - 1 - i; j++) {
                if (componentSizes[j] > componentSizes[j + 1]) {
                    int tmp = componentSizes[j];
                    componentSizes[j] = componentSizes[j + 1];
                    componentSizes[j + 1] = tmp;
                }
            }
        }

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < componentCount; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(componentSizes[i]);
        }
        System.out.println(out);
    }

    private static void hanoi(int n, char from, char to, char aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to);
        moveDisk(from, to);
        hanoi(n - 1, aux, to, from);
    }

    private static void moveDisk(char from, char to) {
        int disk = pop(from);
        push(to, disk);

        int maxH = hA;
        if (hB > maxH) {
            maxH = hB;
        }
        if (hC > maxH) {
            maxH = hC;
        }
        stepMaxHeight[stepIndex++] = maxH;
    }

    private static int pop(char rod) {
        if (rod == 'A') {
            return rodA[--hA];
        } else if (rod == 'B') {
            return rodB[--hB];
        } else {
            return rodC[--hC];
        }
    }

    private static void push(char rod, int disk) {
        if (rod == 'A') {
            rodA[hA++] = disk;
        } else if (rod == 'B') {
            rodB[hB++] = disk;
        } else {
            rodC[hC++] = disk;
        }
    }
}
