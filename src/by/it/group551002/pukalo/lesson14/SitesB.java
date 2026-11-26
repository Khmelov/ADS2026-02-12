package by.it.group551002.pukalo.lesson14;

import java.util.*;

public class SitesB {
    static class DSU {
        int[] parent, size;
        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }
        int find(int x) {
            return parent[x] == x ? x : (parent[x] = find(parent[x]));
        }
        void union(int a, int b) {
            a = find(a); b = find(b);
            if (a == b) return;
            if (size[a] < size[b]) {
                int t = a; a = b; b = t;
            }
            parent[b] = a;
            size[a] += size[b];
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Map<String, Integer> id = new HashMap<>();
        List<int[]> pairs = new ArrayList<>();
        int count = 0;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.equals("end")) break;
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\+");
            if (parts.length == 2) {
                String a = parts[0].trim();
                String b = parts[1].trim();

                if (!id.containsKey(a)) { id.put(a, count++); }
                if (!id.containsKey(b)) { id.put(b, count++); }

                pairs.add(new int[]{id.get(a), id.get(b)});
            }
        }

        DSU dsu = new DSU(count);
        for (int[] p : pairs) {
            dsu.union(p[0], p[1]);
        }

        Map<Integer, Integer> clusters = new HashMap<>();
        for (int i = 0; i < count; i++) {
            int root = dsu.find(i);
            clusters.put(root, clusters.getOrDefault(root, 0) + 1);
        }

        List<Integer> sizes = new ArrayList<>(clusters.values());
        // Сортируем по убыванию, как требует тест
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(sizes.get(i));
        }
        System.out.println(sb.toString());
    }
}