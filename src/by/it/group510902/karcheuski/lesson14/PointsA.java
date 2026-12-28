package by.it.group510902.karcheuski.lesson14;

import java.util.*;

public class PointsA {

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

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]); // сжатие пути
            }
            return parent[x];
        }

        void union(int x, int y) {
            int rx = find(x);
            int ry = find(y);
            if (rx == ry) return;
            // эвристика по размеру поддерева
            if (size[rx] < size[ry]) {
                int t = rx; rx = ry; ry = t;
            }
            parent[ry] = rx;
            size[rx] += size[ry];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        if (!sc.hasNextDouble()) return;
        double D = sc.nextDouble();
        int N = sc.nextInt();

        double[][] points = new double[N][3];
        for (int i = 0; i < N; i++) {
            points[i][0] = sc.nextDouble();
            points[i][1] = sc.nextDouble();
            points[i][2] = sc.nextDouble();
        }

        DSU dsu = new DSU(N);

        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];

                // В тесте используется Math.hypot, поэтому используем точно такую же формулу
                double dist = Math.hypot(Math.hypot(dx, dy), dz);

                if (dist < D) {
                    dsu.union(i, j);
                }
            }
        }

        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for (int i = 0; i < N; i++) {
            clusterSizes.merge(dsu.find(i), 1, Integer::sum);
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values());

        // ВАЖНО: Сортируем ПО УБЫВАНИЮ, как ожидает тест (60 2 1)
        Collections.sort(sizes, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb.toString());

        sc.close();
    }
}
