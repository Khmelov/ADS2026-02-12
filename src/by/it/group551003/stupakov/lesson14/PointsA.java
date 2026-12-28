package by.it.group551003.stupakov.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class PointsA {

    static int[] parent;
    static int[] size;

    static int find(int x) {
        if (parent[x] != x)
            parent[x] = find(parent[x]);
        return parent[x];
    }

    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb)
            return;
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        double[] x = new double[n];
        double[] y = new double[n];
        double[] z = new double[n];
        parent = new int[n];
        size = new int[n];

        for (int i = 0; i < n; i++) {
            x[i] = scanner.nextDouble();
            y[i] = scanner.nextDouble();
            z[i] = scanner.nextDouble();
            parent[i] = i;
            size[i] = 1;
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = x[i] - x[j];
                double dy = y[i] - y[j];
                double dz = z[i] - z[j];
                if (dx * dx + dy * dy + dz * dz < d * d)
                    union(i, j);
            }
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < n; i++)
            if (find(i) == i)
                sizes.add(size[i]);
        Collections.sort(sizes, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int s : sizes)
            sb.append(s).append(" ");
        System.out.println(sb.toString().trim());
    }
}