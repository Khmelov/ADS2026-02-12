package by.it.group551001.bolbas.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        Map<String, String> parent = new HashMap<>();
        Map<String, Integer> rank = new HashMap<>();

        void makeSet(String x) {
            parent.putIfAbsent(x, x);
            rank.putIfAbsent(x, 0);
        }

        String find(String x) {
            String p = parent.get(x);
            if (!p.equals(x)) {
                String root = find(p);
                parent.put(x, root); // сжатие пути
                return root;
            }
            return x;
        }

        void union(String x, String y) {
            String rx = find(x), ry = find(y);
            if (rx.equals(ry)) return;
            int rankX = rank.get(rx), rankY = rank.get(ry);
            if (rankX < rankY) {
                parent.put(rx, ry);
            } else if (rankX > rankY) {
                parent.put(ry, rx);
            } else {
                parent.put(ry, rx);
                rank.put(rx, rankX + 1);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            if (parts.length != 2) continue;

            String a = parts[0].trim();
            String b = parts[1].trim();
            dsu.makeSet(a);
            dsu.makeSet(b);
            dsu.union(a, b);
        }

        Map<String, Integer> clusterSizes = new HashMap<>();
        for (String site : dsu.parent.keySet()) {
            String root = dsu.find(site);
            clusterSizes.merge(root, 1, Integer::sum);
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values());
        sizes.sort(Collections.reverseOrder()); // по УБЫВАНИЮ

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}