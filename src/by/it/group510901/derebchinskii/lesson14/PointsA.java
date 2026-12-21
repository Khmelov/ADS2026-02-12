package by.it.group510901.derebchinskii.lesson14;

import java.util.Scanner;

public class PointsA {
    private record Point(int x, int y, int z) {
        double squaredDistance(Point other) {
            double dx = (double) x - other.x;
            double dy = (double) y - other.y;
            double dz = (double) z - other.z;
            return dx * dx + dy * dy + dz * dz;
        }
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int radius = input.nextInt();
        Point[] points = new Point[input.nextInt()];
        DisjointSets groups = new DisjointSets(points.length);
        double square = (double) radius * radius;
        for (int index = 0; index < points.length; index++) {
            Point point = new Point(input.nextInt(), input.nextInt(), input.nextInt());
            points[index] = point;
            for (int other = 0; other < index && radius > 0; other++) {
                if (point.squaredDistance(points[other]) < square) groups.union(index, other);
            }
        }
        System.out.println(groups.sortedSizes(false));
    }
}
