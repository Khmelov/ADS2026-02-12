package by.it.group551003.sologub.lesson14;

import java.util.ArrayList;
import java.util.Collections;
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
            int root = parent.get(x);
            if (root != x) {
                root = find(root);
                parent.set(x, root);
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
                int tmp = rootA;
                rootA = rootB;
                rootB = tmp;
            }
            parent.set(rootB, rootA);
            size.set(rootA, size.get(rootA) + size.get(rootB));
        }

        List<Integer> componentSizes() {
            List<Integer> sizes = new ArrayList<>();
            for (int i = 0; i < parent.size(); i++) {
                if (parent.get(i) == i) {
                    sizes.add(size.get(i));
                }
            }
            sizes.sort(Collections.reverseOrder());
            return sizes;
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
            if (plusIndex < 0) {
                continue;
            }

            String leftSite = line.substring(0, plusIndex).trim();
            String rightSite = line.substring(plusIndex + 1).trim();
            if (leftSite.isEmpty() || rightSite.isEmpty()) {
                continue;
            }

            int idLeft = siteToId.computeIfAbsent(leftSite, k -> dsu.addNode());
            int idRight = siteToId.computeIfAbsent(rightSite, k -> dsu.addNode());

            dsu.union(idLeft, idRight);
        }
        scanner.close();

        List<Integer> sizes = dsu.componentSizes();
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(sizes.get(i));
        }
        System.out.println(out);
    }
}