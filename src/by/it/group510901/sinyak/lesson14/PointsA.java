package by.it.group510901.sinyak.lesson14;

import java.util.Arrays;
import java.util.Collections;
import java.util.Scanner;

public class PointsA {
    private static int[] parent;
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double d = scanner.nextDouble();
        int n = scanner.nextInt();

        double[] x = new double[n];
        double[] y = new double[n];
        double[] z = new double[n];

        for (int i = 0; i < n; i++) {
            x[i] = scanner.nextDouble();
            y[i] = scanner.nextDouble();
            z[i] = scanner.nextDouble();
        }

        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dx = x[i] - x[j];
                double dy = y[i] - y[j];
                double dz = z[i] - z[j];
                double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (dist < d) {
                    union(i, j);
                }
            }
        }

        int[] componentSize = new int[n];
        for (int i = 0; i < n; i++) {
            componentSize[find(i)]++;
        }

        int clusters = 0; // подсчет количества групп
        for (int i = 0; i < n; i++) {
            if (componentSize[i] > 0) {
                clusters++;
            }
        }

        Integer[] result = new Integer[clusters];
        int k = 0;
        for (int i = 0; i < n; i++) {
            if (componentSize[i] > 0) {
                result[k++] = componentSize[i];
            }
        }
        Arrays.sort(result, Collections.reverseOrder());

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < result.length; i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(result[i]);
        }
        System.out.println(out);
    }

    private static int find(int v) {
        int root = v;
        while (parent[root] != root) {
            root = parent[root];
        }
        while (parent[v] != root) { //переподвешиваение всех узлов на пути к корню к самому корню
            int next = parent[v];
            parent[v] = root;
            v = next;
        }
        return root;
    }

    private static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) {
            return;
        }
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }
}
