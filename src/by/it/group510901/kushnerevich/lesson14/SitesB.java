package by.it.group510901.kushnerevich.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        int[] parent;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        void union(int x, int y) {
            int rootX = find(x);
            int rootY = find(y);
            if (rootX != rootY) {
                if (size[rootX] < size[rootY]) {
                    parent[rootX] = rootY;
                    size[rootY] += size[rootX];
                } else {
                    parent[rootY] = rootX;
                    size[rootX] += size[rootY];
                }
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // каждому сайту даём свой номер
        Map<String, Integer> siteToId = new HashMap<>();
        // храним все рёбра между сайтами в виде пар номеров
        List<int[]> edges = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.equals("end")) {
                break;
            }

            String[] parts = line.split("\\+");
            if (parts.length == 2) {
                String site1 = parts[0].trim();
                String site2 = parts[1].trim();

                // если сайта ещё нет - даём новый номер
                // если уже есть - возвращаем старый
                int id1 = siteToId.computeIfAbsent(site1, k -> siteToId.size());
                int id2 = siteToId.computeIfAbsent(site2, k -> siteToId.size());

                // запоминаем связь как ребро между двумя номерами
                edges.add(new int[]{id1, id2});
            }
        }

        // количество сайтов - размер dsu
        int n = siteToId.size();
        if (n == 0) {
            return;
        }

        DSU dsu = new DSU(n);

        // проходим по всем связям и объединяем сайты в кластеры
        for (int[] edge : edges) {
            dsu.union(edge[0], edge[1]);
        }

        // считаем размеры кластеров
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        clusterSizes.sort(Collections.reverseOrder()); // по убыванию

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