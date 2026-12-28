package by.it.group510901.pshanichny.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class PointsA {

    private static class Point {
        final double x;
        final double y;
        final double z;

        Point(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i; // Изначально каждая точка — корень своего кластера
                size[i] = 1;   // Размер каждого кластера равен 1
            }
        }

        // Поиск корня множества
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединение двух кластеров с эвристикой по размеру
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            // Подвешиваем меньшее дерево к корню большего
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
        scanner.useLocale(Locale.US); // Корректно читает дробные числа с точкой

        if (!scanner.hasNextDouble()) {
            return;
        }
        double maxDist = scanner.nextDouble();
        int n = scanner.nextInt();

        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            double x = scanner.nextDouble();
            double y = scanner.nextDouble();
            double z = scanner.nextDouble();
            points[i] = new Point(x, y, z);
        }

        DSU dsu = new DSU(n);
        double maxDistSq = maxDist * maxDist;

        // Проверяем все уникальные пары точек (i, j)
        if (maxDist > 0) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double dx = points[i].x - points[j].x;
                    double dy = points[i].y - points[j].y;
                    double dz = points[i].z - points[j].z;
                    double distSq = dx * dx + dy * dy + dz * dz;

                    if (distSq < maxDistSq) {
                        dsu.union(i, j);
                    }
                }
            }
        }

        // Собираем размеры всех итоговых кластеров
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        // Сортируем размеры по возрастанию
        clusterSizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes.get(i));
        }
        System.out.println(sb);
    }
}