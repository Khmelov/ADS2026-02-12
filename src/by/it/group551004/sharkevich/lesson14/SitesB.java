package by.it.group551004.sharkevich.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        private final int[] parent;
        private final int[] rank;
        private final int[] size;

        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
                size[i] = 1;
            }
        }

        // find с сокращением пути (path halving)
        int find(int x) {
            while (parent[x] != x) {
                parent[x] = parent[parent[x]];
                x = parent[x];
            }
            return x;
        }

        // Объединение с эвристикой по рангу
        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;

            if (rank[a] < rank[b]) {
                int t = a;
                a = b;
                b = t;
            }
            parent[b] = a;
            if (rank[a] == rank[b]) rank[a]++;
            size[a] += size[b];
        }

        Map<Integer, Integer> clusterSizes() {
            Map<Integer, Integer> map = new HashMap<>();
            for (int i = 0; i < parent.length; i++) {
                int r = find(i);
                map.merge(r, 1, Integer::sum);
            }
            return map;
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Map<String, Integer> index = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;

            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;

            String a = parts[0].trim();
            String b = parts[1].trim();

            int ia = index.computeIfAbsent(a, k -> index.size());
            int ib = index.computeIfAbsent(b, k -> index.size());

            edges.add(new int[]{ia, ib});
        }

        DSU dsu = new DSU(index.size());
        for (int[] e : edges) {
            dsu.union(e[0], e[1]);
        }

        List<Integer> sizes = new ArrayList<>(dsu.clusterSizes().values());
        Collections.sort(sizes, Collections.reverseOrder()); // по убыванию

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}