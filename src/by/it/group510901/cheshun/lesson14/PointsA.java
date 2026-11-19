package by.it.group510901.cheshun.lesson14;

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
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) {
            int t = ra; ra = rb; rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNext()) return;

        double D = sc.nextDouble();
        int N = sc.nextInt();

        double[][] pts = new double[N][3];
        for (int i = 0; i < N; i++) {
            pts[i][0] = sc.nextDouble();
            pts[i][1] = sc.nextDouble();
            pts[i][2] = sc.nextDouble();
        }

        parent = new int[N];
        size = new int[N];
        for (int i = 0; i < N; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        double D2 = D * D;
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {
                double dx = pts[i][0] - pts[j][0];
                double dy = pts[i][1] - pts[j][1];
                double dz = pts[i][2] - pts[j][2];
                double dist2 = dx * dx + dy * dy + dz * dz;

                if (dist2 < D2) {
                    union(i, j);
                }
            }
        }

        Map<Integer, Integer> cnt = new HashMap<>();
        for (int i = 0; i < N; i++) {
            cnt.merge(find(i), 1, Integer::sum);
        }

        List<Integer> res = new ArrayList<>(cnt.values());
        // В тестах ожидается порядок по убыванию (например, "60 2 1")
        Collections.sort(res, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < res.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(res.get(i));
        }
        System.out.println(sb);
    }
}