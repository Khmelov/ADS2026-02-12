package by.it.group551003.dobrolovich.lesson14;
import java.util.*;

public class PointsA {
    static int[] parent;
    static int[] size;

    static int find(int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    static void union(int a, int b) {
        a = find(a);
        b = find(b);
        if (a == b) {
            return;
        }
        if (size[a] < size[b]) {
            int t = a;
            a = b;
            b = t;
        }
        parent[b] = a;
        size[a] += size[b];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        long d = sc.nextLong();
        int n = sc.nextInt();
        long[][] p = new long[n][3];
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            p[i][0] = sc.nextLong();
            p[i][1] = sc.nextLong();
            p[i][2] = sc.nextLong();
            parent[i] = i;
            size[i] = 1;
        }
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long dx = p[i][0] - p[j][0];
                long dy = p[i][1] - p[j][1];
                long dz = p[i][2] - p[j][2];
                if (dx * dx + dy * dy + dz * dz < d * d) {
                    union(i, j);
                }
            }
        }
        List<Integer> res = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (find(i) == i) {
                res.add(size[i]);
            }
        }
        res.sort(Collections.reverseOrder());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < res.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(res.get(i));
        }
        System.out.println(sb);
    }
}