package by.it.group551001.gaiduk.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> idBySite = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;

            String a = parts[0].trim();
            String b = parts[1].trim();

            int ia = idBySite.computeIfAbsent(a, k -> idBySite.size());
            int ib = idBySite.computeIfAbsent(b, k -> idBySite.size());
            edges.add(new int[]{ia, ib});
        }

        int n = idBySite.size();
        DSU dsu = new DSU(n);

        for (int[] edge : edges) {
            dsu.union(edge[0], edge[1]);
        }

        int[] clusterSizes = new int[n];
        for (int i = 0; i < n; i++) {
            clusterSizes[dsu.find(i)]++;
        }

        List<Integer> result = new ArrayList<>();
        for (int size : clusterSizes) {
            if (size > 0) {
                result.add(size);
            }
        }

        // Ожидается порядок УБЫВАНИЯ
        Collections.sort(result, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(result.get(i));
        }
        System.out.println(sb);
    }

    private static class DSU {
        private final int[] parent;
        private final int[] rank;

        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) return;

            if (rank[a] < rank[b]) {
                int tmp = a;
                a = b;
                b = tmp;
            }
            parent[b] = a;
            if (rank[a] == rank[b]) rank[a]++;
        }
    }
}