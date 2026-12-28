package by.it.group510901.pshanichny.lesson14;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class SitesB {

    private static class DSU {
        private final int[] parent;
        private final int[] size;

        DSU(int n) {
            parent = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                size[i] = 1;
            }
        }

        // Эвристика 2: сжатие пути (path compression)
        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        // Эвристика 1: объединение по размеру поддерева (union by size)
        void union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return;
            }
            if (size[rootA] < size[rootB]) {
                int temp = rootA;
                rootA = rootB;
                rootB = temp;
            }
            parent[rootB] = rootA;
            size[rootA] += size[rootB];
        }
    }

    private static int getId(String site, Map<String, Integer> siteToId) {
        Integer id = siteToId.get(site);
        if (id == null) {
            id = siteToId.size();
            siteToId.put(site, id);
        }
        return id;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Присваиваем каждому уникальному сайту числовой индекс 0, 1, 2, ...
        Map<String, Integer> siteToId = new HashMap<>();
        List<int[]> links = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }

            // Символ '+' в регулярных выражениях нужно экранировать через \\+
            String[] parts = line.split("\\+");
            if (parts.length != 2) {
                continue;
            }

            int idA = getId(parts[0].trim(), siteToId);
            int idB = getId(parts[1].trim(), siteToId);
            links.add(new int[]{idA, idB});
        }

        int n = siteToId.size();
        DSU dsu = new DSU(n);

        // Объединяем связанные сайты в кластеры
        for (int[] link : links) {
            dsu.union(link[0], link[1]);
        }

        // Собираем размеры итоговых кластеров (только по корням)
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.parent[i] == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        // Сортировка по убыванию (как в примере "5 3 2 2 2 2" и автотестах)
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