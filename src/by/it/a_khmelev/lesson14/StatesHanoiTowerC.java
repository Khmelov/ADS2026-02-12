package by.it.a_khmelev.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;

public class StatesHanoiTowerC {

    // Структура данных DSU на примитивных массивах (без использования коллекций)
    static class DSU {
        int[] parent;
        int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Эвристика 2: Сокращение пути (Path Compression)
        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]);
        }

        // Эвристика 1: Объединение по размеру поддерева (Union by Size)
        public void union(int i, int j) {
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
    }

    // Вспомогательные стеки для симуляции стержней без динамических коллекций
    static int[][] rods;
    static int[] sizes;

    // Массив для сохранения максимальных высот на каждом из шагов (начиная с 1-го)
    static int[] maxHeights;
    static int currentStepIndex = 0;

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.trim().isEmpty()) {
            return;
        }
        int n = Integer.parseInt(line.trim());
        int totalSteps = (1 << n) - 1; // 2^N - 1 шагов

        rods = new int[3][n + 1];
        sizes = new int[3];

        // Инициализация стержня A: диски от N до 1 (N - на дне, 1 - на вершине)
        for (int i = n; i >= 1; i--) {
            rods[0][sizes[0]++] = i;
        }
        // Стержни B и C изначально пусты
        sizes[1] = 0;
        sizes[2] = 0;

        maxHeights = new int[totalSteps];
        currentStepIndex = 0;

        // Запуск рекурсии Ханойских башен (0 - A, 1 - B, 2 - C)
        hanoi(n, 0, 1, 2);

        // Строим DSU для всех шагов
        DSU dsu = new DSU(totalSteps);

        // Группируем шаги с одинаковой наибольшей высотой пирамиды
        // Для быстрого объединения сохраняем первый встреченный индекс шага с данной максимальной высотой
        int maxPossibleHeight = n;
        int[] firstOccurrence = new int[maxPossibleHeight + 1];
        Arrays.fill(firstOccurrence, -1);

        for (int i = 0; i < totalSteps; i++) {
            int h = maxHeights[i];
            if (firstOccurrence[h] == -1) {
                firstOccurrence[h] = i;
            } else {
                dsu.union(firstOccurrence[h], i);
            }
        }

        // Собираем размеры получившихся поддеревьев
        int[] roots = new int[totalSteps];
        int rootCount = 0;
        for (int i = 0; i < totalSteps; i++) {
            if (dsu.parent[i] == i) {
                roots[rootCount++] = dsu.size[i];
            }
        }

        // Обрезаем массив по реальному количеству уникальных корневых элементов и сортируем по возрастанию
        int[] resultSizes = Arrays.copyOf(roots, rootCount);
        Arrays.sort(resultSizes);

        // Вывод результатов через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < resultSizes.length; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(resultSizes[i]);
        }
        System.out.println(sb.toString());
    }

    private static void hanoi(int disks, int from, int to, int aux) {
        if (disks == 0) {
            return;
        }
        hanoi(disks - 1, from, aux, to);

        // Выполняем перемещение одного диска
        int disk = rods[from][--sizes[from]];
        rods[to][sizes[to]++] = disk;

        // Фиксируем максимальную высоту среди стержней A, B, C после текущего шага
        int maxHeight = Math.max(sizes[0], Math.max(sizes[1], sizes[2]));
        maxHeights[currentStepIndex++] = maxHeight;

        hanoi(disks - 1, aux, to, from);
    }
}
