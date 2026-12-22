package by.it.group510901.filimonova.lesson01.lesson14;

import java.util.Scanner;

// кольца лежат на стержне, нужно перенести на другой стержень, третий вспомогательный
// кольца переносфятся только по одному
// после каждого хода смотрим на высоту стержней и берем наибольшую
// все шаги с одинаковой наибольшей высотой объединяем в дсу в одно пооддерево
// вывести по возрастанию

public class StatesHanoiTowerC {

    static int[] parent; // parent[i] - родитель шага i; корень: parent[i] == i
    static int[] size;   // size[i] - число шагов в поддереве с корнем i

    // Поиск корня со сжатием пути
    static int find(int x) {
        if (parent[x] == x) {
            return x;
        }
        parent[x] = find(parent[x]); // подвешиваем x сразу к корню
        return parent[x];
    }

    // Объединение по размеру поддерева: меньшее дерево - под большее
    static void union(int a, int b) {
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

    // height[0], height[1], height[2] - число колец на стержнях A, B, C
    static int[] height = new int[3];
    // номер текущего шага
    static int step = 0;
    // номер первого шага, на котором наибольшая высота была равна h
    // (-1, если такого шага ещё не было)
    static int[] firstStepWithMax;

    // Переложить одно кольцо со стержня from на стержень to и обработать новое состояние
    static void moveDisk(int from, int to) {
        height[from]--;
        height[to]++;

        // наибольшая высота среди трёх стержней после этого хода
        int max = height[0];
        if (height[1] > max) {
            max = height[1];
        }
        if (height[2] > max) {
            max = height[2];
        }

        if (firstStepWithMax[max] == -1) {
            firstStepWithMax[max] = step;      // первый шаг с такой высотой - он станет якорем
        } else {
            union(firstStepWithMax[max], step); // шаг с той же высотой - присоединяем к его группе
        }
        step++;
    }

    // Классический рекурсивный алгоритм: перенести n колец с from на to, используя aux как вспомогательный
    static void hanoi(int n, int from, int to, int aux) {
        if (n == 0) {
            return;
        }
        hanoi(n - 1, from, aux, to); // 1) n-1 верхних колец убираем на вспомогательный стержень
        moveDisk(from, to);          // 2) самое большое кольцо - на целевой стержень
        hanoi(n - 1, aux, to, from); // 3) n-1 колец кладём сверху на большое
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt(); // высота стартовой пирамиды

        int totalSteps = (1 << n) - 1; // минимальное число ходов = 2^n - 1

        // в начале каждый шаг - отдельное множество
        parent = new int[totalSteps];
        size = new int[totalSteps];
        for (int i = 0; i < totalSteps; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // высота может быть от 0 до n
        firstStepWithMax = new int[n + 1];
        for (int h = 0; h <= n; h++) {
            firstStepWithMax[h] = -1;
        }

        // стартовое состояние: все n колец на A (индекс 0), B (1) и C (2) пустые
        height[0] = n;
        height[1] = 0;
        height[2] = 0;
        step = 0;

        hanoi(n, 0, 1, 2); // переносим с A на B, C - вспомогательный

        // размеры групп: у каждой высоты, которая встречалась, берём размер её дерева
        int[] sizes = new int[n + 1];
        int count = 0;
        for (int h = 0; h <= n; h++) {
            if (firstStepWithMax[h] != -1) {
                sizes[count] = size[find(firstStepWithMax[h])];
                count++;
            }
        }

        // сортировка вставками по ВОЗРАСТАНИЮ
        for (int i = 1; i < count; i++) {
            int current = sizes[i];
            int j = i - 1;
            while (j >= 0 && sizes[j] > current) {
                sizes[j + 1] = sizes[j];
                j--;
            }
            sizes[j + 1] = current;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes[i]);
        }
        System.out.println(sb);
    }
}
