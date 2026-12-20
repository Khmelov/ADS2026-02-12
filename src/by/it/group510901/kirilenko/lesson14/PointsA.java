package by.it.group510901.kirilenko.lesson14;
import java.util.*;

public class PointsA {

    static int[] parent;
    static int[] size;

    static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);

        if (a == b) return;

        if (size[a] < size[b]) {
            int temp = a;
            a = b;
            b = temp;
        }

        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        double d = sc.nextDouble();
        int n = sc.nextInt();

        int[][] points = new int[n][3];

        parent = new int[n];
        size = new int[n];

        for (int i = 0; i < n; i++) {
            points[i][0] = sc.nextInt();
            points[i][1] = sc.nextInt();
            points[i][2] = sc.nextInt();

            parent[i] = i;
            size[i] = 1;
        }

        double d2 = d * d;

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {

                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];

                double distance2 = dx * dx + dy * dy + dz * dz;

                if (distance2 < d2) {
                    union(i, j);
                }
            }
        }

        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (find(i) == i) {
                result.add(size[i]);
            }
        }

        Collections.sort(result, Collections.reverseOrder());

        for (int i = 0; i < result.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result.get(i));
        }
    }
}
