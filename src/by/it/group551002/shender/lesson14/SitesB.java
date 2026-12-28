package by.it.group551002.shender.lesson14;

import java.util.*;

public class SitesB {
    private static int[] parent;
    private static int[] size;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteToId = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            String s1 = parts[0].trim();
            String s2 = parts[1].trim();

            int id1 = siteToId.computeIfAbsent(s1, k -> siteToId.size());
            int id2 = siteToId.computeIfAbsent(s2, k -> siteToId.size());
            edges.add(new int[]{id1, id2});
        }

        int n = siteToId.size();
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int[] edge : edges) {
            union(edge[0], edge[1]);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (parent[i] == i) {
                clusterSizes.add(size[i]);
            }
        }
        Collections.sort(clusterSizes, Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(clusterSizes.get(i));
        }
        System.out.println(sb);
    }

    private static int find(int v) {
        if (parent[v] != v) {
            parent[v] = find(parent[v]);
        }
        return parent[v];
    }

    private static void union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA != rootB) {
            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }
}