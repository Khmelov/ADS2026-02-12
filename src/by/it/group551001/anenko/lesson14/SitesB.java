package by.it.group551001.anenko.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int v) {
            if (v == parent[v]) {
                return v;
            }
            return parent[v] = find(parent[v]);
        }

        void union(int a, int b) {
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

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> siteToIndex = new HashMap<>();
        List<int[]> connections = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end") || line.isEmpty()) {
                break;
            }

            String[] parts = line.split("\\+");
            if (parts.length == 2) {
                String site1 = parts[0].trim();
                String site2 = parts[1].trim();

                siteToIndex.putIfAbsent(site1, siteToIndex.size());
                siteToIndex.putIfAbsent(site2, siteToIndex.size());

                int id1 = siteToIndex.get(site1);
                int id2 = siteToIndex.get(site2);

                connections.add(new int[]{id1, id2});
            }
        }

        int totalSites = siteToIndex.size();
        DSU dsu = new DSU(totalSites);

        for (int[] edge : connections) {
            dsu.union(edge[0], edge[1]);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < totalSites; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        clusterSizes.sort(Collections.reverseOrder());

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