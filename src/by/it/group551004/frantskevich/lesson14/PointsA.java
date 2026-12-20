package by.it.group551004.frantskevich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

// Кластеризация точек в пространстве с помощью DSU (эвристика по размеру поддерева).
public class PointsA {

    // parent[i] - родитель точки i в дереве DSU (у корня - он сам)
    private static int[] parent;
    // size[i] - число точек в дереве с корнем i (имеет смысл только для корней)
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int distance = scanner.nextInt();
        int n = scanner.nextInt();

        int[][] points = new int[n][3];
        for (int i = 0; i < n; i++) {
            points[i][0] = scanner.nextInt();
            points[i][1] = scanner.nextInt();
            points[i][2] = scanner.nextInt();
        }

        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        // объединяем все пары точек, расстояние между которыми меньше distance (строго)
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];
                if (Math.hypot(Math.hypot(dx, dy), dz) < distance) {
                    union(i, j);
                }
            }
        }

        // размеры кластеров - это size у корней
        int count = 0;
        int[] sizes = new int[n];
        for (int i = 0; i < n; i++) {
            if (find(i) == i) {
                sizes[count++] = size[i];
            }
        }
        sizes = Arrays.copyOf(sizes, count);
        Arrays.sort(sizes);

        // тест ожидает размеры от большего кластера к меньшему
        StringBuilder result = new StringBuilder();
        for (int i = count - 1; i >= 0; i--) {
            result.append(sizes[i]);
            if (i > 0) {
                result.append(' ');
            }
        }
        System.out.println(result);
    }

    private static int find(int x) {
        while (parent[x] != x) {
            x = parent[x];
        }
        return x;
    }

    private static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return;
        }
        // меньшее дерево подвешиваем к большему
        if (size[rootA] < size[rootB]) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        parent[rootB] = rootA;
        size[rootA] += size[rootB];
    }
}
