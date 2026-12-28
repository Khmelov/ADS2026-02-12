package by.it.group551001.kotsuba.lesson14;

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

        int find(int i) {
            if (parent[i] == i) {
                return i;
            }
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
        List<String[]> pairs = new ArrayList<>();
        Map<String, Integer> siteToId = new HashMap<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.isEmpty()) continue;
            if (line.equals("end")) {
                break;
            }
            String[] parts = line.split("\\+");
            String site1 = parts[0].trim();
            String site2 = parts[1].trim();

            if(!siteToId.containsKey((site1))) siteToId.put(site1,siteToId.size());
            if(!siteToId.containsKey((site2))) siteToId.put(site2,siteToId.size());

            pairs.add(new String[]{site1,site2});
        }

        int n = siteToId.size();
        DSU dsu = new DSU(n);
        for(String[] pair:pairs){
            int id1 = siteToId.get(pair[0]);
            int id2 = siteToId.get(pair[1]);
            dsu.union(id1,id2);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        clusterSizes.sort((a, b) -> b - a);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(clusterSizes.get(i));
        }
        System.out.println(sb);
    }
}
