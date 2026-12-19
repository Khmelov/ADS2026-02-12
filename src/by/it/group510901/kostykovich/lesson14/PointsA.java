package by.it.group510901.kostykovich.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {
    private final int[] parent;
    private final int[] size;

    public PointsA(int count) {
        parent = new int[count];
        size = new int[count];
        for (int i = 0; i < count; i++) {
            parent[i] = i;
            size[i] = 1;
        }
    }

    public int find(int point) {
        while (parent[point] != point) {
            point = parent[point];
        }
        return point;
    }

    public void union(int first, int second) {
        int firstRoot = find(first);
        int secondRoot = find(second);
        if (firstRoot == secondRoot) {
            return;
        }


        if (size[firstRoot] < size[secondRoot]) {
            int temporary = firstRoot;
            firstRoot = secondRoot;
            secondRoot = temporary;
        }
        parent[secondRoot] = firstRoot;
        size[firstRoot] += size[secondRoot];
    }

    private static boolean areClose(int[] first, int[] second, int distance) {
        long dx = (long) first[0] - second[0];
        long dy = (long) first[1] - second[1];
        long dz = (long) first[2] - second[2];
        if (Math.abs(dx) >= distance || Math.abs(dy) >= distance || Math.abs(dz) >= distance) {
            return false;
        }

        long distanceSquared = (long) distance * distance;
        return dx * dx + dy * dy < distanceSquared - dz * dz;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int distance = scanner.nextInt();
        int pointCount = scanner.nextInt();
        int[][] points = new int[pointCount][3];
        for (int i = 0; i < pointCount; i++) {
            points[i][0] = scanner.nextInt();
            points[i][1] = scanner.nextInt();
            points[i][2] = scanner.nextInt();
        }

        PointsA groups = new PointsA(pointCount);
        for (int i = 0; i < pointCount; i++) {
            for (int j = i + 1; j < pointCount; j++) {
                if (areClose(points[i], points[j], distance)) {
                    groups.union(i, j);
                }
            }
        }

        int[] clusterSizes = new int[pointCount];
        int clusterCount = 0;
        for (int i = 0; i < pointCount; i++) {
            // Размер берём только у представителя группы.
            if (groups.parent[i] == i) {
                clusterSizes[clusterCount++] = groups.size[i];
            }
        }

        Arrays.sort(clusterSizes, 0, clusterCount);
        // Тест ожидает размеры кластеров по убыванию.
        StringBuilder result = new StringBuilder();
        for (int i = clusterCount - 1; i >= 0; i--) {
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(clusterSizes[i]);
        }
        System.out.println(result);
    }
}
