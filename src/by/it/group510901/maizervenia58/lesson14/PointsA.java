package by.it.group510901.maizervenia58.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {

    // Массивы родителей и размеров множеств DSU
    static int[] parent;
    static int[] size;

    // Поиск корня множества
    static int find(int x) {
        while (parent[x] != x) {
            x = parent[x];
        }
        return x;
    }

    // Объединение двух множеств по размеру
    static void union(int a, int b) {
        a = find(a);
        b = find(b);

        if (a == b) return;

        // Меньшее дерево присоединяем к большему
        if (size[a] < size[b]) {
            int t = a; a = b; b = t;
        }

        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Ввод допустимого расстояния и количества точек
        double d = sc.nextDouble();
        int n = sc.nextInt();

        // Массивы координат точек
        double[] x = new double[n];
        double[] y = new double[n];
        double[] z = new double[n];

        // Считывание координат
        for (int i = 0; i < n; i++) {
            x[i] = sc.nextDouble();
            y[i] = sc.nextDouble();
            z[i] = sc.nextDouble();
        }

        // Инициализация DSU: каждая точка — отдельное множество
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // Проверка расстояний между всеми парами точек
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = x[i] - x[j];
                double dy = y[i] - y[j];
                double dz = z[i] - z[j];

                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

                // Объединяем точки, если расстояние меньше D
                if (dist < d) {
                    union(i, j);
                }
            }
        }

        // Сбор размеров кластеров
        int count = 0;
        int[] res = new int[n];
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) {
                res[count++] = size[i];
            }
        }

        // Сортировка размеров кластеров по убыванию
        Arrays.sort(res, 0, count);

        for (int i = count - 1; i >= 0; i--) {
            System.out.print(res[i] + " ");
        }
    }
}