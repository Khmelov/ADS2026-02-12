package by.it.group510901.kaleeva.lesson14;

import java.util.*;

public class PointsA {

    // Класс системы непересекающихся множеств (DSU) с эвристикой по размеру поддерева.
    private static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i; // Изначально каждая точка сама себе корень
                size[i] = 1;   // Размер каждого кластера равен 1
            }
        }

        // Находит корень кластера, к которому относится точка x.
        int find(int x) {
            while (x != parent[x]) {
                x = parent[x];
            }
            return x;
        }

        // Объединяет два кластера, подвешивая меньший к большему.
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA != rootB) {
                if (size[rootA] < size[rootB]) {
                    parent[rootA] = rootB;
                    size[rootB] += size[rootA];
                } else {
                    parent[rootB] = rootA;
                    size[rootA] += size[rootB];
                }
            }
        }
    }

    public static void main(String[] args) {
        // Считываем допустимое расстояние D и количество точек N.
        Scanner scanner = new Scanner(System.in);
        double maxDist = scanner.nextDouble();
        int n = scanner.nextInt();

        // Считываем координаты X, Y, Z для каждой из N точек.
        double[][] points = new double[n][3];
        for (int i = 0; i < n; i++) {
            points[i][0] = scanner.nextDouble();
            points[i][1] = scanner.nextDouble();
            points[i][2] = scanner.nextDouble();
        }

        // Проверяем все пары точек: если расстояние строго меньше D — объединяем их в один кластер.
        DSU dsu = new DSU(n);
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                //считаем разности координат по каждой из трёх осей.
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];
                //вычисляем евклидово расстояние между точками
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

                if (dist < maxDist) {
                    //объединяем кластеры точек i и j
                    dsu.union(i, j);
                }
            }
        }

        // Собираем размеры всех корневых кластеров, сортируем по возрастанию и выводим через пробел.
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }
        clusterSizes.sort(Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            System.out.print(clusterSizes.get(i) + (i == clusterSizes.size() - 1 ? "" : " "));
        }
        System.out.println();
    }
}