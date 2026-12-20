package by.it.group510902.petrenko.lesson14;
import java.util.*;
public class PointsA {
    // Массивы для DSU
    static int[] parent;
    static int[] size;
    // Функция для поиска корня
    static int find(int i) {
        if (parent[i] == i) {
            return i;
        }
        return parent[i] = find(parent[i]);
    }
    // Функция для объединения двух множеств
    static void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);
        if (rootI != rootJ) {
            // Присоединяем меньшее дерево к большему
            if (size[rootI] < size[rootJ]) {
                parent[rootI] = rootJ;
                size[rootJ] += size[rootI];
            } else {
                parent[rootJ] = rootI;
                size[rootI] += size[rootJ];
            }
        }
    }
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Считываем D и N
        double D = scanner.nextDouble();
        int N = scanner.nextInt();
        // Считываем координаты точек
        double[][] points = new double[N][3];
        for (int i = 0; i < N; i++) {
            points[i][0] = scanner.nextDouble();
            points[i][1] = scanner.nextDouble();
            points[i][2] = scanner.nextDouble();
        }
        // Инициализация DSU
        parent = new int[N];
        size = new int[N];
        for (int i = 0; i < N; i++) {
            parent[i] = i;
            size[i] = 1;
        }
        // Попарное сравнение точек
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];
                double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (distance < D) {
                    union(i, j);
                }
            }
        }
        // Подсчет размеров кластеров
        int[] clusterSizes = new int[N];
        for (int i = 0; i < N; i++) {
            clusterSizes[find(i)]++;
        }
        int[] realSizes = new int[N];
        int count = 0;
        for (int i = 0; i < N; i++) {
            if (clusterSizes[i] > 0) {
                realSizes[count++] = clusterSizes[i];
            }
        }
        // Сортировка по убыванию
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (realSizes[j] < realSizes[j + 1]) {
                    int temp = realSizes[j];
                    realSizes[j] = realSizes[j + 1];
                    realSizes[j + 1] = temp;
                }
            }
        }
        // Вывод результата
        for (int i = 0; i < count; i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(realSizes[i]);
        }
        System.out.println();
        scanner.close();
    }
}