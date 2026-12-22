package by.it.group551003.molchan.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import java.util.StringJoiner;

public class PointsA {

    private int[] parent;
    private int[] size;

    public static void main(String[] args) {
        new PointsA().solve();
    }

    private void solve() {
        Scanner scanner = new Scanner(System.in);
        double distance = Double.parseDouble(scanner.next());
        int count = scanner.nextInt();

        double[][] points = new double[count][3];
        for (int i = 0; i < count; i++) {
            for (int j = 0; j < 3; j++) {
                points[i][j] = Double.parseDouble(scanner.next());
            }
        }

        parent = new int[count];
        size = new int[count];
        for (int i = 0; i < count; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                if (isNear(points[i], points[j], distance)) {
                    union(i, j);
                }
            }
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            if (find(i) == i) {
                sizes.add(size[i]);
            }
        }
        sizes.sort(Collections.reverseOrder());

        StringJoiner result = new StringJoiner(" ");
        for (int clusterSize : sizes) {
            result.add(String.valueOf(clusterSize));
        }
        System.out.println(result);
    }

    private boolean isNear(double[] first, double[] second, double distance) {
        double dx = first[0] - second[0];
        double dy = first[1] - second[1];
        double dz = first[2] - second[2];
        return Math.hypot(Math.hypot(dx, dy), dz) < distance;
    }

    private int find(int point) {
        while (parent[point] != point) {
            point = parent[point];
        }
        return point;
    }

    private void union(int first, int second) {
        int firstRoot = find(first);
        int secondRoot = find(second);
        if (firstRoot != secondRoot) {
            if (size[firstRoot] < size[secondRoot]) {
                int temp = firstRoot;
                firstRoot = secondRoot;
                secondRoot = temp;
            }
            parent[secondRoot] = firstRoot;
            size[firstRoot] += size[secondRoot];
        }
    }
}
