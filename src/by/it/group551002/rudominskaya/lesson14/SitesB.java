package by.it.group551002.rudominskaya.lesson14;

import java.util.*;

public class SitesB {
    static class DSU {
        List<Integer> parent = new ArrayList<>();
        List<Integer> size = new ArrayList<>();

        int makeSet() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        int find(int x) {
            int p = parent.get(x);
            if (p != x) {
                p = find(p);
                parent.set(x, p);
            }
            return p;
        }

        void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX == rootY) {
                return;
            }
            if (size.get(rootX) < size.get(rootY)) {
                int temp = rootX;
                rootX = rootY;
                rootY = temp;
            }
            parent.set(rootY, rootX);
            size.set(rootX, size.get(rootX) + size.get(rootY));
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteToId = new HashMap<>();
        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            int plusIdx = line.indexOf('+');
            if (plusIdx == -1) {
                continue;
            }

            String site1 = line.substring(0, plusIdx).trim();
            String site2 = line.substring(plusIdx + 1).trim();

            int id1 = siteToId.computeIfAbsent(site1, k -> dsu.makeSet());
            int id2 = siteToId.computeIfAbsent(site2, k -> dsu.makeSet());

            dsu.union(id1, id2);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < dsu.parent.size(); i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.size.get(i));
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
