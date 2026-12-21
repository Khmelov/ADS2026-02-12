package by.it.group510901.nekhviadovich.lesson14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SitesB {

    static class DSU {
        private final List<Integer> parent = new ArrayList<>();
        private final List<Integer> size = new ArrayList<>();

        public int makeSet() {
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
                    int temp = rootI;
                    rootI = rootJ;
                    rootJ = temp;
                }
                parent.set(rootJ, rootI);
                size.set(rootI, size.get(rootI) + size.get(rootJ));
            }
        }

        public int getSize(int i) {
            return size.get(i);
        }

        public int getParent(int i) {
            return parent.get(i);
        }

        public int totalElements() {
            return parent.size();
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
            if (line.isEmpty()) {
                continue;
            }

            int plusIndex = line.indexOf('+');
            if (plusIndex == -1) continue;

            String site1 = line.substring(0, plusIndex);
            String site2 = line.substring(plusIndex + 1);

            int id1 = siteToId.computeIfAbsent(site1, k -> dsu.makeSet());
            int id2 = siteToId.computeIfAbsent(site2, k -> dsu.makeSet());

            dsu.union(id1, id2);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < dsu.totalElements(); i++) {
            if (dsu.getParent(i) == i) {
                clusterSizes.add(dsu.getSize(i));
            }
        }

        // Сортируем по убыванию, как требует тест
        clusterSizes.sort(Collections.reverseOrder());

        for (int i = 0; i < clusterSizes.size(); i++) {
            System.out.print(clusterSizes.get(i) + (i == clusterSizes.size() - 1 ? "" : " "));
        }
        System.out.println();
    }
}
