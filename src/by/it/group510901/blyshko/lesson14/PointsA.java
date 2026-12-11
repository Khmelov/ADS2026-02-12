package by.it.group510901.blyshko.lesson14;

import java.util.Scanner;

public class PointsA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int distance = scanner.nextInt();
        int count = scanner.nextInt();
        int[][] points = new int[count][3];
        DisjointSet dsu = new DisjointSet(count);
        for (int i = 0; i < count; i++) {
            for (int axis = 0; axis < 3; axis++) points[i][axis] = scanner.nextInt();
            for (int j = 0; j < i; j++) {
                double dx = (double) points[i][0] - points[j][0];
                double dy = (double) points[i][1] - points[j][1];
                double dz = (double) points[i][2] - points[j][2];
                if (distance > 0 && dx * dx + dy * dy + dz * dz < (double) distance * distance) {
                    dsu.union(i, j);
                }
            }
        }
        System.out.println(dsu.sortedSizes(false));
    }
}
