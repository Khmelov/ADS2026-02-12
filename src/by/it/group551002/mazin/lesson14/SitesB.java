package by.it.group551002.mazin.lesson14;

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
        List<Integer> parent = new ArrayList<>();
        List<Integer> size = new ArrayList<>();

        int addSite() {
            int id = parent.size();
            parent.add(id);
            size.add(1);
            return id;
        }

        int find(int v) {
            if (v == parent.get(v)) {
                return v;
            }
            int root = find(parent.get(v));
            parent.set(v, root);
            return root;
        }

        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a != b) {
                if (size.get(a) < size.get(b)) {
                    int temp = a;
                    a = b;
                    b = temp;
                }
                parent.set(b, a);
                size.set(a, size.get(a) + size.get(b));
            }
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
            if (plusIndex == -1) {
                continue;
            }

            String site1 = line.substring(0, plusIndex);
            String site2 = line.substring(plusIndex + 1);

            int id1 = siteToId.computeIfAbsent(site1, k -> dsu.addSite());
            int id2 = siteToId.computeIfAbsent(site2, k -> dsu.addSite());

            dsu.union(id1, id2);
        }

        List<Integer> clusterSizes = new ArrayList<>();
        int totalSites = dsu.parent.size();
        for (int i = 0; i < totalSites; i++) {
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
        System.out.println(sb);
    }
}


