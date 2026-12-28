package by.it.group510902.Borisyuk.lesson14;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class PointsA { static class Point {
    double x, y, z;

    Point(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}

    static class DSU {
        int[] parent; // хранит родителя для каждого элемента
        int[] size;   // хранит размер кластера (только для корней)

        // каждая точка — отдельный кластер размера 1
        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // поиск корня кластера со сжатием путей
        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            // рекурсивно находим корень и сразу подвешиваем к нему текущую вершину
            return parent[i] = find(parent[i]);
        }

        // объединение двух кластеров с эвристикой по размеру
        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                // присоединяем меньший кластер к большему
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

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // считываем допустимое расстояние D и количество точек N
        if (!scanner.hasNextDouble()) return;
        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            double x = scanner.nextDouble();
            double y = scanner.nextDouble();
            double z = scanner.nextDouble();
            points[i] = new Point(x, y, z);
        }

        DSU dsu = new DSU(n);
        double dSquared = d * d;

        // перебираем все уникальные пары точек
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (getDistanceSquared(points[i], points[j]) < dSquared) {
                    dsu.union(i, j);
                }
            }
        }

        // собираем размеры всех сформированных кластеров
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            // корнем кластера является элемент, который ссылается сам на себя
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        // сортируем размеры по возрастанию
        clusterSizes.sort(Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            System.out.print(clusterSizes.get(i));
            if (i < clusterSizes.size() - 1) {
                System.out.print(" ");
            }
        }
    }

    // вычисление квадрата евклидова расстояния
    private static double getDistanceSquared(Point p1, Point p2) {
        double dx = p1.x - p2.x;
        double dy = p1.y - p2.y;
        double dz = p1.z - p2.z;
        return dx * dx + dy * dy + dz * dz;
    }
}

