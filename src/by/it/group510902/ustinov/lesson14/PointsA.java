package by.it.group510902.ustinov.lesson14;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

// Кластеризация точек в трёхмерном пространстве с помощью DSU.
// Точки объединяются, если расстояние между ними принадлежит [0, D).
public class PointsA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextDouble()) {
            return;
        }
        double distanceRequired = scanner.nextDouble();
        int count = scanner.nextInt();

        DSU<Point> dsu = new DSU<>();
        Point[] points = new Point[count];

        for (int i = 0; i < count; i++) {
            int x = scanner.nextInt();
            int y = scanner.nextInt();
            int z = scanner.nextInt();
            points[i] = new Point(x, y, z);
            dsu.makeSet(points[i]);
        }

        // Проверяем все пары точек; при допустимом расстоянии объединяем их
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < i; j++) {
                if (points[i].distanceTo(points[j]) < distanceRequired) {
                    dsu.union(points[i], points[j]);
                }
            }
        }

        // Размеры кластеров: по одному значению на каждую компоненту
        List<Integer> clusterSizes = new ArrayList<>();
        Set<Point> roots = new HashSet<>();
        for (Point point : dsu) { // итератор DSU по всем элементам
            Point root = dsu.findSet(point);
            if (roots.add(root)) { // новый корень - значит новая компонента
                clusterSizes.add(dsu.getClusterSize(root));
            }
        }

        // По условию примера и теста — по убыванию
        clusterSizes.sort((a, b) -> b - a);

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(clusterSizes.get(i));
        }
        System.out.println(result);
    }

    // Точка в трёхмерном пространстве; равенство — по ссылке (как в DSU)
    static class Point {
        int x, y, z;

        Point(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        double distanceTo(Point other) {
            return Math.hypot(Math.hypot(x - other.x, y - other.y), z - other.z);
        }
    }
}
