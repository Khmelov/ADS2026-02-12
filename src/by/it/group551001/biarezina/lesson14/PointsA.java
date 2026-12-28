package by.it.group551001.biarezina.lesson14;

//Создайте класс PointsA с методом main.
//
//Пусть у нас есть набор точек в трехмерном пространстве,
//и мы хотим разбить их на кластеры на основе расстояний между ними.
//
//Используем структуру данных DSU
//с эвристикой по рангу или размеру поддерева
//для объединения близких точек в один кластер.
//
//С консоли вводится допустимое расстояние D между точками НЕ ВКЛЮЧИТЕЛЬНО [0,D) и число точек N,
//а затем в каждой новой строке вводится точка с координатами X Y Z через пробел.
//
//Точки объединяются в DSU если расстояние между ними допустимо.
//Нужно вывести на консоль число точек в полученных кластерах (в порядке возрастания).
//Пример:
//
//Ввод:
//2 8
//1 1 1
//9 9 9
//1 2 2
//9 8 9
//3 2 3
//3 4 4
//8 8 9
//5 6 5
//
//Вывод:
//3 5

import java.util.*;

public class PointsA {

    // Структура данных DSU с эвристикой по рангу и сжатием путей
    static class DSU {
        int[] parent;
        int[] rank;

        public DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]); // Сжатие путей
        }

        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                // Объединение по рангу
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                } else {
                    parent[rootJ] = rootI;
                    rank[rootI]++;
                }
            }
        }
    }

    // Вспомогательный класс для хранения координат точки в 3D пространстве
    static class Point {
        double x, y, z;

        public Point(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public double distanceTo(Point other) {
            double dx = this.x - other.x;
            double dy = this.y - other.y;
            double dz = this.z - other.z;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextDouble()) {
            return;
        }
        double D = scanner.nextDouble();
        int N = scanner.nextInt();

        Point[] points = new Point[N];
        for (int i = 0; i < N; i++) {
            double x = scanner.nextDouble();
            double y = scanner.nextDouble();
            double z = scanner.nextDouble();
            points[i] = new Point(x, y, z);
        }

        DSU dsu = new DSU(N);

        // Сравниваем каждую пару точек и объединяем, если расстояние строго меньше D
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                if (points[i].distanceTo(points[j]) < D) {
                    dsu.union(i, j);
                }
            }
        }

        // Подсчитываем размеры каждого кластера по корневым элементам
        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i);
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1);
        }

        // Собираем размеры и сортируем их в порядке убывания
        List<Integer> sizes = new ArrayList<>(clusterSizes.values());
        sizes.sort(Collections.reverseOrder());

        // Вывод результатов через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            sb.append(sizes.get(i));
            if (i < sizes.size() - 1) {
                sb.append(" ");
            }
        }
        System.out.println(sb.toString());
    }
}