package by.it.a_khmelev.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringTokenizer;

public class PointsA {

    static class DSU {
        private final int[] parent;
        private final int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            // Эвристика сжатия путей
            return parent[i] = find(parent[i]);
        }

        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);

            if (rootI != rootJ) {
                // Эвристика объединения по размеру поддерева
                if (size[rootI] < size[rootJ]) {
                    int temp = rootI;
                    rootI = rootJ;
                    rootJ = temp;
                }
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }

        public int getSize(int i) {
            return size[i];
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        StringTokenizer st = new StringTokenizer(line);
        double d = Double.parseDouble(st.nextToken());
        int n = Integer.parseInt(st.nextToken());

        double[][] points = new double[n][3];
        for (int i = 0; i < n; i++) {
            while (st == null || !st.hasMoreTokens()) {
                String nextLine = reader.readLine();
                if (nextLine == null) break;
                st = new StringTokenizer(nextLine);
            }
            points[i][0] = Double.parseDouble(st.nextToken());
            points[i][1] = Double.parseDouble(st.nextToken());
            points[i][2] = Double.parseDouble(st.nextToken());
        }

        DSU dsu = new DSU(n);
        double dSquared = d * d;

        // Перебираем все пары точек и объединяем те, расстояние между которыми строго меньше D
        if (d > 0) {
            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double dx = points[i][0] - points[j][0];
                    double dy = points[i][1] - points[j][1];
                    double dz = points[i][2] - points[j][2];
                    double distSq = dx * dx + dy * dy + dz * dz;

                    if (distSq < dSquared) {
                        dsu.union(i, j);
                    }
                }
            }
        }

        // Собираем размеры всех корневых вершин (уникальных кластеров)
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.getSize(i));
            }
        }

        // Сортируем размеры по убыванию (требование автотеста)
        clusterSizes.sort(Collections.reverseOrder());

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                output.append(" ");
            }
            output.append(clusterSizes.get(i));
        }
        System.out.println(output);
    }
}