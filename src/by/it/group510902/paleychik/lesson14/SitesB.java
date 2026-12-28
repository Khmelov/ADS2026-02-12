package by.it.group510902.paleychik.lesson14;

import java.util.*;

public class SitesB {

    private static class DSU {
        private final List<Integer> parent = new ArrayList<>();
        private final List<Integer> size = new ArrayList<>();

        public int makeSet() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        public int find(int x) {
            int p = parent.get(x);
            if (p != x) {
                p = find(p);
                parent.set(x, p);
            }
            return p;
        }

        public void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);

            if (rootX != rootY) {
                if (size.get(rootX) < size.get(rootY)) {
                    int temp = rootX;
                    rootX = rootY;
                    rootY = temp;
                }
                parent.set(rootY, rootX);
                size.set(rootX, size.get(rootX) + size.get(rootY));
            }
        }

        public int getSize(int x) {
            return size.get(find(x));
        }

        public int count() {
            return parent.size();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Integer> siteToId = new HashMap<>();
        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if ("end".equals(line)) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            int plusIndex = line.indexOf('+');
            if (plusIndex == -1) {
                continue;
            }

            String site1 = line.substring(0, plusIndex);
            String site2 = line.substring(plusIndex + 1);

            int id1 = siteToId.computeIfAbsent(site1, k -> dsu.makeSet());
            int id2 = siteToId.computeIfAbsent(site2, k -> dsu.makeSet());

            dsu.union(id1, id2);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < dsu.count(); i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.getSize(i));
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
        System.out.println(sb);
    }
}