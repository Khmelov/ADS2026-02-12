package by.it.group551003.kalvinkovskaya.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> siteToId = new HashMap<>();
        DSU dsu = new DSU();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();

            if (line.equals("end"))
                break;

            if (line.isEmpty())
                continue;

            String[] parts = line.split("\\+");
            if (parts.length != 2)
                continue;

            String site1 = parts[0].trim();
            String site2 = parts[1].trim();

            int id1 = siteToId.computeIfAbsent(site1, k -> dsu.addElement());
            int id2 = siteToId.computeIfAbsent(site2, k -> dsu.addElement());

            dsu.union(id1, id2);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        int totalSites = siteToId.size();

        for (int i = 0; i < totalSites; i++) {
            if (dsu.parent.get(i) == i)
                clusterSizes.add(dsu.size.get(i));
        }

        Collections.sort(clusterSizes);
        clusterSizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            sb.append(clusterSizes.get(i));
            if (i < clusterSizes.size() - 1) {
                sb.append(" ");
            }
        }

        System.out.println(sb.toString());
        scanner.close();
    }

    static class DSU {
        List<Integer> parent;
        List<Integer> size;

        public DSU() {
            parent = new ArrayList<>();
            size = new ArrayList<>();
        }

        public int addElement() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        public int find(int i) {
            if (parent.get(i) == i) {
                return i;
            }
            int root = find(parent.get(i));
            parent.set(i, root);
            return root;
        }

        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);

            if (rootI != rootJ) {
                if (size.get(rootI) < size.get(rootJ)) {
                    parent.set(rootI, rootJ);
                    size.set(rootJ, size.get(rootJ) + size.get(rootI));
                } else {
                    parent.set(rootJ, rootI);
                    size.set(rootI, size.get(rootI) + size.get(rootJ));
                }
            }
        }
    }
}
