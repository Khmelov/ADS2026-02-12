package by.it.group510902.shimul.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SitesB {

    private static class DSU {
        private final List<Integer> parent = new ArrayList<>();
        private final List<Integer> size = new ArrayList<>();

        public int addNode() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        // Эвристика 1: сокращение (сжатие) пути
        public int find(int x) {
            int root = x;
            while (parent.get(root) != root) {
                root = parent.get(root);
            }
            while (parent.get(x) != root) {
                int next = parent.get(x);
                parent.set(x, root);
                x = next;
            }
            return root;
        }

        // Эвристика 2: объединение по размеру поддерева
        public void union(int a, int b) {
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

        public List<Integer> getClusterSizes() {
            List<Integer> result = new ArrayList<>();
            for (int i = 0; i < parent.size(); i++) {
                if (parent.get(i) == i) {
                    result.add(size.get(i));
                }
            }
            return result;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        Map<String, Integer> siteToId = new HashMap<>();
        DSU dsu = new DSU();

        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.equals("end")) {
                break;
            }
            if (line.startsWith("input:")) {
                line = line.substring("input:".length()).trim();
            }
            if (line.isEmpty()) {
                continue;
            }

            int plusIndex = line.indexOf('+');
            if (plusIndex == -1) {
                continue;
            }

            String leftSite = line.substring(0, plusIndex).trim();
            String rightSite = line.substring(plusIndex + 1).trim();

            int id1 = siteToId.computeIfAbsent(leftSite, k -> dsu.addNode());
            int id2 = siteToId.computeIfAbsent(rightSite, k -> dsu.addNode());

            dsu.union(id1, id2);
        }

        List<Integer> clusterSizes = dsu.getClusterSizes();
        clusterSizes.sort(Comparator.reverseOrder());

        StringBuilder output = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                output.append(' ');
            }
            output.append(clusterSizes.get(i));
        }

        System.out.println(output.toString());
    }
}