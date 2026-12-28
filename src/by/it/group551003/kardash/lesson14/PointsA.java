package by.it.group551003.kardash.lesson14;
import java.util.*;

public class PointsA {

    // DSU (Система непересекающихся множеств) с эвристикой по размеру и сжатием путей
    static class DSU {
        int[] parent; // родитель каждого элемента
        int[] size;   // размер поддерева для каждого корня

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i; // каждый элемент — корень своего множества
                size[i] = 1;
            }
        }

        // Находит корень множества с применением сжатия путей (path compression)
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединяет два множества по эвристике размера (меньшее к большему)
        void union(int x, int y) {
            int rx = find(x);
            int ry = find(y);
            if (rx == ry) return;

            if (size[rx] < size[ry]) {
                int tmp = rx; rx = ry; ry = tmp;
            }
            parent[ry] = rx;
            size[rx] += size[ry];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Считываем допустимое расстояние D и количество точек N
        int D = sc.nextInt();
        int N = sc.nextInt();

        // Считываем координаты N точек в трёхмерном пространстве
        int[][] points = new int[N][3];
        for (int i = 0; i < N; i++) {
            points[i][0] = sc.nextInt();
            points[i][1] = sc.nextInt();
            points[i][2] = sc.nextInt();
        }

        DSU dsu = new DSU(N);

        // Проверяем все пары точек и объединяем, если расстояние < D
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dist = Math.hypot(
                        Math.hypot(points[i][0] - points[j][0], points[i][1] - points[j][1]),
                        points[i][2] - points[j][2]
                );

                if (dist < D) {
                    dsu.union(i, j);
                }
            }
        }

        // Собираем размеры кластеров по корням множеств
        Map<Integer, Integer> clusters = new HashMap<>();
        for (int i = 0; i < N; i++) {
            int root = dsu.find(i);
            clusters.put(root, dsu.size[root]);
        }

        // Получаем список размеров и сортируем по убыванию
        List<Integer> result = new ArrayList<>(clusters.values());
        Collections.sort(result, Collections.reverseOrder());

        // Выводим размеры кластеров через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(result.get(i));
        }
        System.out.println(sb.toString());
    }
}

