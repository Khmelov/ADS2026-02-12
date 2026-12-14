package by.it.group551004.ateeq.lesson14;

import java.util.*;

public class PointsA {

    static class DisjointSetUnion {
        int[] parent;
        int[] size;

        DisjointSetUnion(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int i) {
            int root = i;
            while (root != parent[root]) {
                root = parent[root];
            }
            int curr = i;
            while (curr != root) {
                int next = parent[curr];
                parent[curr] = root;
                curr = next;
            }
            return root;
        }

        void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);
            if (rootI != rootJ) {
                if (size[rootI] < size[rootJ]) {
                    parent[rootI] = rootJ;
                    size[rootJ] += size[rootI];
                } else {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (scanner.hasNextInt()) {
            int distance = scanner.nextInt();
            int n = scanner.nextInt();
            int[][] points = new int[n][3];

            for (int i = 0; i < n; i++) {
                points[i][0] = scanner.nextInt();
                points[i][1] = scanner.nextInt();
                points[i][2] = scanner.nextInt();
            }

            DisjointSetUnion dsu = new DisjointSetUnion(n);

            for (int i = 0; i < n; i++) {
                for (int j = i + 1; j < n; j++) {
                    double d = Math.hypot(
                            Math.hypot(points[i][0] - points[j][0], points[i][1] - points[j][1]),
                            points[i][2] - points[j][2]
                    );
                    if (d < distance) {
                        dsu.union(i, j);
                    }
                }
            }

            List<Integer> clusterSizes = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (dsu.parent[i] == i) {
                    clusterSizes.add(dsu.size[i]);
                }
            }

            clusterSizes.sort(new Comparator<Integer>() {
                @Override
                public int compare(Integer o1, Integer o2) {
                    return o2.compareTo(o1);
                }
            });

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < clusterSizes.size(); i++) {
                if (i > 0) {
                    sb.append(" ");
                }
                sb.append(clusterSizes.get(i));
            }
            System.out.println(sb.toString());
        }
    }
}
