package by.it.group510901.oblavatskaya.lesson14;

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

        // find со сжатием пути
        int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);   // сжимаем путь к корню
        }

        // union по размеру
        void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (size[rootI] < size[rootJ]) {   // меньшее подвешиваем к большему
                    int temp = rootI;
                    rootI = rootJ;
                    rootJ = temp;
                }
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }

    static class Point {
        double x, y, z;
        Point(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextDouble()) return;

        double D = scanner.nextDouble();   // допустимое расстояние
        int N = scanner.nextInt();         // количество точек

        Point[] points = new Point[N];     // массив точек
        for (int i = 0; i < N; i++) {
            points[i] = new Point(scanner.nextDouble(), scanner.nextDouble(), scanner.nextDouble());
        }

        DSU dsu = new DSU(N);  // DSU на N точек

        // перебираем все пары i < j
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                // евклидово расстояние
                double dist = Math.sqrt(
                        Math.pow(points[i].x - points[j].x, 2) +
                                Math.pow(points[i].y - points[j].y, 2) +
                                Math.pow(points[i].z - points[j].z, 2)
                );
                if (dist < D) dsu.union(i, j);   // меньше D — объединяем (D не включается)
            }
        }

        // собираем размеры кластеров
        int[] rootSizes = new int[N];
        int count = 0;
        for (int i = 0; i < N; i++) {
            if (dsu.find(i) == i) {                // i — корень
                rootSizes[count++] = dsu.size[i];
            }
        }

        // сортировка по убыванию
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (rootSizes[j] < rootSizes[j + 1]) {
                    int temp = rootSizes[j];
                    rootSizes[j] = rootSizes[j + 1];
                    rootSizes[j + 1] = temp;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(rootSizes[i]);
            if (i < count - 1) sb.append(" ");
        }
        System.out.println(sb.toString());
    }
    }