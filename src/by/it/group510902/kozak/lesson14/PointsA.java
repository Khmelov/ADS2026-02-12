package by.it.group510902.kozak.lesson14;


import java.util.*;

public class PointsA {

    // Класс для хранения координат точки
    static class Point {
        double x;
        double y;
        double z;

        Point(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        // Вычисление расстояния между двумя точками
        double distance(Point other) {
            double dx = x - other.x;
            double dy = y - other.y;
            double dz = z - other.z;

            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    // Структура DSU
    static class DSU {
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

        // Поиск корня множества с сжатием путей
        int find(int v) {
            if (parent[v] != v) {
                parent[v] = find(parent[v]);
            }

            return parent[v];
        }

        // Объединение двух множеств по размеру
        void union(int a, int b) {
            a = find(a);
            b = find(b);

            if (a == b) {
                return;
            }

            if (size[a] < size[b]) {
                int temp = a;
                a = b;
                b = temp;
            }

            parent[b] = a;
            size[a] += size[b];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        Point[] points = new Point[n];

        DSU dsu = new DSU(n);

        // Считываем координаты точек
        for (int i = 0; i < n; i++) {
            double x = scanner.nextDouble();
            double y = scanner.nextDouble();
            double z = scanner.nextDouble();

            points[i] = new Point(x, y, z);
        }

        // Проверяем расстояние между каждой парой точек
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                if (points[i].distance(points[j]) < d) {
                    dsu.union(i, j);
                }
            }
        }

        // Получаем размеры всех кластеров
        List<Integer> clusters = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                clusters.add(dsu.size[i]);
            }
        }

        // Сортируем размеры кластеров по возрастанию
        clusters.sort(Collections.reverseOrder());

        // Выводим результат
        for (int size : clusters) {
            System.out.print(size + " ");
        }

        scanner.close();
    }
}

