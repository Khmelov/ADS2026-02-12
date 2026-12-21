package by.it.group551001.kondratiev.lesson14;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static class DSU {
        private final List<Integer> parent = new ArrayList<>();
        private final List<Integer> size = new ArrayList<>();

        int addNode() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        int find(int x) {
            int root = x;
            while (parent.get(root) != root) {
                root = parent.get(root);
            }
            int current = x;
            while (current != root) {
                int next = parent.get(current);
                parent.set(current, root);
                current = next;
            }
            return root;
        }

        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            if (size.get(rootA) < size.get(rootB)) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }
            parent.set(rootB, rootA);
            size.set(rootA, size.get(rootA) + size.get(rootB));
        }

        int getSize(int root) {
            return size.get(root);
        }

        int count() {
            return parent.size();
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

            int plusIndex = line.indexOf('+');
            if (plusIndex < 0) {
                continue;
            }

            String leftSite = line.substring(0, plusIndex).trim();
            String rightSite = line.substring(plusIndex + 1).trim();

            int idLeft = siteToId.computeIfAbsent(leftSite, k -> dsu.addNode());
            int idRight = siteToId.computeIfAbsent(rightSite, k -> dsu.addNode());

            if (!leftSite.equals(rightSite)) {
                dsu.union(idLeft, idRight);
            }
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < dsu.count(); i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.getSize(i));
            }
        }

        clusterSizes.sort(Comparator.reverseOrder());

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(clusterSizes.get(i));
        }

        System.out.println(out);
    }
}
