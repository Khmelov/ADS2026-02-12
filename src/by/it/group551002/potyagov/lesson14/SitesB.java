package by.it.group551002.potyagov.lesson14;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SitesB {

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        Map<String, Integer> siteIndex = new HashMap<>();
        List<int[]> edges = new ArrayList<>();
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            int plus = line.indexOf('+');
            if (plus < 0) {
                continue;
            }
            String a = line.substring(0, plus);
            String b = line.substring(plus + 1);
            int ia = siteIndex.computeIfAbsent(a, k -> siteIndex.size());
            int ib = siteIndex.computeIfAbsent(b, k -> siteIndex.size());
            edges.add(new int[]{ia, ib});
        }
        reader.close();

        int n = siteIndex.size();
        int[] parent = new int[n];
        int[] size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }

        for (int[] edge : edges) {
            union(parent, size, edge[0], edge[1]);
        }

        Map<Integer, Integer> byRoot = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(parent, i);
            byRoot.merge(root, 1, Integer::sum);
        }

        List<Integer> sizes = new ArrayList<>(byRoot.values());
        sizes.sort(Collections.reverseOrder());

        StringBuilder out = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                out.append(' ');
            }
            out.append(sizes.get(i));
        }
        System.out.println(out);
    }

    private static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    private static void union(int[] parent, int[] size, int a, int b) {
        int ra = find(parent, a);
        int rb = find(parent, b);
        if (ra == rb) {
            return;
        }
        if (size[ra] < size[rb]) {
            int tmp = ra;
            ra = rb;
            rb = tmp;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }
}
