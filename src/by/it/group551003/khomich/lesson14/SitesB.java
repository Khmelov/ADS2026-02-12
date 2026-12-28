package by.it.group551003.khomich.lesson14;

import java.util.*;

public class SitesB {
    static class DSU {
        int[] parent;
        int[] size;

        DSU(int capacity) {
            parent = new int[capacity];
            size = new int[capacity];
            for (int i = 0; i < capacity; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int i) {
            if (parent[i] == i) return i;
            return parent[i] = find(parent[i]);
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
        Map<String, Integer> siteId = new HashMap<>();
        List<int[]> links = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end") || line.isEmpty()) break;

            int plusIdx = line.indexOf('+');
            if (plusIdx != -1) {
                String site1 = line.substring(0, plusIdx).trim();
                String site2 = line.substring(plusIdx + 1).trim();

                int id1 = siteId.computeIfAbsent(site1, k -> siteId.size());
                int id2 = siteId.computeIfAbsent(site2, k -> siteId.size());

                links.add(new int[]{id1, id2});
            }
        }

        int n = siteId.size();
        DSU dsu = new DSU(n);
        for (int[] link : links)
            dsu.union(link[0], link[1]);

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < n; i++)
            if (dsu.parent[i] == i)
                sizes.add(dsu.size[i]);

        sizes.sort((a, b) -> b - a);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(sizes.get(i));
        }
        System.out.println(sb.toString());
    }
}