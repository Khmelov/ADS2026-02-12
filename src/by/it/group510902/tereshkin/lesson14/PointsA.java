package by.it.group510902.tereshkin.lesson14;

import java.util.*;
import java.util.Arrays;
import java.util.Scanner;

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

        // Поиск корня со сжатием путей
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Объединение по размеру
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);

            if (rootA == rootB) {
                return;
            }

            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }

            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        double D = scanner.nextDouble();
        int n = scanner.nextInt();

        double[][] points = new double[n][3];

        for (int i = 0; i < n; i++) {
            points[i][0] = scanner.nextDouble();
            points[i][1] = scanner.nextDouble();
            points[i][2] = scanner.nextDouble();
        }

        DSU dsu = new DSU(n);

        // Проверяем все пары точек
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];

                double distance = Math.sqrt(
                        dx * dx + dy * dy + dz * dz
                );

                if (distance < D) {
                    dsu.union(i, j);
                }
            }
        }

        // Подсчитываем количество точек в каждом кластере
        int[] clusterSizes = new int[n];

        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            clusterSizes[root]++;
        }

        // Собираем размеры непустых кластеров
        int count = 0;

        for (int i = 0; i < n; i++) {
            if (clusterSizes[i] > 0) {
                count++;
            }
        }

        int[] result = new int[count];
        int index = 0;

        for (int i = 0; i < n; i++) {
            if (clusterSizes[i] > 0) {
                result[index++] = clusterSizes[i];
            }
        }

        // Сортировка по убыванию
        Arrays.sort(result);

        StringBuilder output = new StringBuilder();

        for (int i = result.length - 1; i >= 0; i--) {
            if (output.length() > 0) {
                output.append(" ");
            }

            output.append(result[i]);
        }

        System.out.println(output);
    }
}