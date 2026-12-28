package by.it.group510901.kushnerevich.lesson14;

import java.util.*;

public class PointsA {

    static class Point {
        double x, y, z;

        Point(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    // dsu - система непересекающихся множеств, чтобы объединять точки в кластеры
    static class DSU {
        int[] parent; // родитель вершины i
        int[] size;   // размер поддерева, актуально только для корней

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // ищем корень множества, к которому принадлежит x
        // делаем сжатие путей: все вершины на пути перевешиваем на корень
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // объединяем два множества, меньшее дерево подвешиваем к корню большего
        void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX != rootY) {
                if (size[rootX] < size[rootY]) {
                    parent[rootX] = rootY;
                    size[rootY] += size[rootX];
                } else {
                    parent[rootY] = rootX;
                    size[rootX] += size[rootY];
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // если на входе нет числа выходим
        if (!scanner.hasNextDouble()) {
            return;
        }

        // читаем допустимое расстояние и кол-во точек
        double distance = scanner.nextDouble();
        int n = scanner.nextInt();

        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            points[i] = new Point(scanner.nextDouble(), scanner.nextDouble(), scanner.nextDouble());
        }

        // создаём dsu
        DSU dsu = new DSU(n);

        // перебираем все пары точек
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                // считаем расстояние в 3d
                double dist = Math.hypot(
                        Math.hypot(points[i].x - points[j].x, points[i].y - points[j].y),
                        points[i].z - points[j].z
                );
                if (dist < distance) {
                    dsu.union(i, j);
                }
            }
        }

        // считаем размеры кластеров: находим корень и увеличиваем счётчик
        Map<Integer, Integer> clusterSizesMap = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            clusterSizesMap.put(root, clusterSizesMap.getOrDefault(root, 0) + 1);
        }

        List<Integer> sizes = new ArrayList<>(clusterSizesMap.values());

        sizes.sort(Collections.reverseOrder()); //по убыванию

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes.get(i));
        }

        System.out.println(sb);
    }
}