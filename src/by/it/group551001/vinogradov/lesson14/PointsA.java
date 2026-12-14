package by.it.group551001.vinogradov.lesson14;

import java.util.Arrays;
import java.util.Scanner;

public class PointsA {
    static class Point {
        int x, y, z;

        Point(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private static int[] parent;
    private static int[] rank;

    static double dist(Point a, Point b) {
        return Math.hypot(Math.hypot(a.x - b.x, a.y - b.y), a.z - b.z);
    }

    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    static void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX == rootY) {
            return;
        }
        if (rank[rootX] < rank[rootY]) {
            parent[rootX] = rootY;
        } else if (rank[rootX] > rank[rootY]) {
            parent[rootY] = rootX;
        } else {
            parent[rootY] = rootX;
            rank[rootX]++;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int d = scanner.nextInt();
        int n = scanner.nextInt();

        Point[] points = new Point[n];
        parent = new int[n];
        rank = new int[n];
        for (int i = 0; i < n; i++) {
            points[i] = new Point(scanner.nextInt(), scanner.nextInt(), scanner.nextInt());
            parent[i] = i;
            rank[i] = 0;
        }
        for (int i = 0; i < n; i++) {
            for (int j = i+1; j < n; j++) {
                if (dist(points[i], points[j]) < d) {
                    union(i, j);
                }
            }
        }
        int[] count = new int[n];
        for (int i = 0; i < n; i++) {
            count[find(i)]++;
        }
        Arrays.sort(count);
        for (int i = n-1; i >= 0; i--) {
            if (count[i] > 0) {
                System.out.print(count[i] + " ");
            }

        }
    }
}
