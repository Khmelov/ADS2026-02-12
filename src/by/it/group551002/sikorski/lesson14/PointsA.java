package by.it.group551002.sikorski.lesson14;
//кластеризация точек
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;

public class PointsA {

    private static class Dsu {
        private final int[] parent;
        private final int[] size;

        Dsu(int count) {
            parent = new int[count];
            size = new int[count];
            Arrays.fill(size, 1);
            for (int i = 0; i < count; i++) {
                parent[i] = i;
            }
        }

        int find(int x) {
            int root = x;
            while (parent[root] != root) {
                root = parent[root];
            }
            while (parent[x] != x) {
                int next = parent[x];
                parent[x] = root;
                x = next;
            }
            return root;
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) {
                return;
            }
            if (size[a] < size[b]) {
                int temp = a;
                a = b;
                b = temp;
            }
            parent[b] = a;
            size[a] += size[b];
        }

        int sizeOf(int x) {
            return size[find(x)];
        }
    }

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String header = reader.readLine();
        while (header != null && header.trim().isEmpty()) {
            header = reader.readLine();
        }
        if (header == null) {
            return;
        }
        String[] first = header.trim().split("\\s+");
        double distance = Double.parseDouble(first[0]);
        int count = Integer.parseInt(first[1]);

        int[][] points = new int[count][3];
        for (int i = 0; i < count; i++) {
            String[] coords = reader.readLine().trim().split("\\s+");
            for (int j = 0; j < 3; j++) {
                points[i][j] = Integer.parseInt(coords[j]);
            }
        }

        Dsu dsu = new Dsu(count);
        for (int i = 0; i < count; i++) {
            for (int j = i + 1; j < count; j++) {
                double dx = points[i][0] - points[j][0];
                double dy = points[i][1] - points[j][1];
                double dz = points[i][2] - points[j][2];
                double current = Math.hypot(Math.hypot(dx, dy), dz);
                if (current < distance) {
                    dsu.union(i, j);
                }
            }
        }

        int[] buckets = new int[count + 1];
        for (int i = 0; i < count; i++) {
            if (dsu.find(i) == i) {
                buckets[dsu.sizeOf(i)]++;
            }
        }

        StringBuilder out = new StringBuilder();
        for (int size = count; size >= 1; size--) {
            for (int i = 0; i < buckets[size]; i++) {
                if (out.length() > 0) {
                    out.append(' ');
                }
                out.append(size);
            }
        }
        System.out.println(out);
    }
}
