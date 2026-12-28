package by.it.group551003.guk.lesson14;

import java.util.*;
import java.io.*;

public class SitesB {

    static int[] parent;
    static int[] size;

    static int find(int x) {
        int root = x;
        while (parent[root] != root) root = parent[root];
        while (parent[x] != root) {
            int next = parent[x];
            parent[x] = root;
            x = next;
        }
        return root;
    }

    static void union(int a, int b) {
        int ra = find(a);
        int rb = find(b);
        if (ra == rb) return;
        if (size[ra] < size[rb]) {
            int t = ra; ra = rb; rb = t;
        }
        parent[rb] = ra;
        size[ra] += size[rb];
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        List<String[]> pairs = new ArrayList<>();
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (line.equals("end")) break;
            int p = line.indexOf('+');
            if (p < 0) continue;
            pairs.add(new String[]{line.substring(0, p).trim(), line.substring(p + 1).trim()});
        }

        parent = new int[pairs.size() * 2];
        size = new int[pairs.size() * 2];

        Map<String, Integer> ids = new HashMap<>();
        int cnt = 0;
        int[][] edges = new int[pairs.size()][2];

        for (int i = 0; i < pairs.size(); i++) {
            for (int k = 0; k < 2; k++) {
                String s = pairs.get(i)[k];
                Integer id = ids.get(s);
                if (id == null) {
                    id = cnt++;
                    ids.put(s, id);
                    parent[id] = id;
                    size[id] = 1;
                }
                edges[i][k] = id;
            }
        }

        for (int i = 0; i < edges.length; i++) {
            union(edges[i][0], edges[i][1]);
        }

        List<Integer> sizes = new ArrayList<>();
        for (int i = 0; i < cnt; i++) {
            if (find(i) == i) sizes.add(size[i]);
        }


        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append(sizes.get(i));
        }
        System.out.println(sb);
    }
}