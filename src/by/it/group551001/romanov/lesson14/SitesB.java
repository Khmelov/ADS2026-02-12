package by.it.group551001.romanov.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        public DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Эвристика сжатия путей
        public int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Эвристика объединения по размеру поддерева
        public void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX == rootY) {
                return;
            }
            if (size[rootX] < size[rootY]) {
                int temp = rootX;
                rootX = rootY;
                rootY = temp;
            }
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        }

        public int getSize(int x) {
            return size[find(x)];
        }

        public boolean isRoot(int x) {
            return parent[x] == x;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteIds = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("end".equals(line)) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            int plusIndex = line.indexOf('+');
            String firstSite = line.substring(0, plusIndex);
            String secondSite = line.substring(plusIndex + 1);

            int id1 = siteIds.computeIfAbsent(firstSite, k -> siteIds.size());
            int id2 = siteIds.computeIfAbsent(secondSite, k -> siteIds.size());
            edges.add(new int[]{id1, id2});
        }

        int totalSites = siteIds.size();
        DSU dsu = new DSU(totalSites);

        for (int[] edge : edges) {
            dsu.union(edge[0], edge[1]);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < totalSites; i++) {
            if (dsu.isRoot(i)) {
                clusterSizes.add(dsu.getSize(i));
            }
        }

        clusterSizes.sort(Collections.reverseOrder());

        StringBuilder result = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                result.append(' ');
            }
            result.append(clusterSizes.get(i));
        }
        System.out.println(result);
    }
}