package by.it.group510901.parkhomenko.lesson14;

import java.io.BufferedInputStream;
import java.util.Scanner;

// Задание A. Группировка близких точек в пространстве.
public class PointsA {
    // Координаты точки в трёхмерном пространстве.
    private record Point(int x, int y, int z) {
        // Проверяем, находятся ли две точки достаточно близко друг к другу.
        boolean isCloseTo(Point other, long limit, long squaredLimit) {
            long dx = (long) x - other.x;
            long dy = (long) y - other.y;
            long dz = (long) z - other.z;
            if (Math.abs(dx) >= limit || Math.abs(dy) >= limit || Math.abs(dz) >= limit) {
                return false;
            }
            // Сравниваем квадраты расстояний без извлечения корня.
            return dz * dz < squaredLimit - dx * dx - dy * dy;
        }
    }

    // Объединяем близкие точки и выводим размеры групп по убыванию.
    public static void main(String[] args) {
        Scanner input = new Scanner(new BufferedInputStream(System.in));
        int distance = input.nextInt();
        int count = input.nextInt();
        long squaredLimit = (long) distance * distance;
        // Создаём массив точек и DSU
        Point[] points = new Point[count];
        DisjointSets clusters = new DisjointSets(count);
        // Считываем очередную точку
        for (int i = 0; i < count; i++) {
            Point point = new Point(input.nextInt(), input.nextInt(), input.nextInt());
            clusters.add();
            // Сравниваем новую точку со всеми предыдущими
            if (distance > 0) {
                for (int j = 0; j < i; j++) {
                    // Проверяем расстояние и объединяем точки
                    if (point.isCloseTo(points[j], distance, squaredLimit)) {
                        clusters.union(i, j);
                    }
                }
            } // сохраняем и выводим результат
            points[i] = point;
        }
        System.out.println(clusters.formatSizes(false));
    }
}
