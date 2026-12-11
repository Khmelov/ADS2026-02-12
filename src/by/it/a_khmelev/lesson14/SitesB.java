package by.it.a_khmelev.lesson14;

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
        private final int[] parent;
        private final int[] rank;
        private final int[] size;

        public DSU(int capacity) {
            parent = new int[capacity];
            rank = new int[capacity];
            size = new int[capacity];
            for (int i = 0; i < capacity; i++) {
                parent[i] = i;
                rank[i] = 0;
                size[i] = 1;
            }
        }

        // Эвристика 2: Сжатие путей (Path Compression)
        public int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]);
        }

        // Эвристика 1: Объединение по рангу (Union by Rank) + учет размера кластера
        public void union(int i, int j) {
            int rootI = find(i);
            int rootJ = find(j);

            if (rootI != rootJ) {
                if (rank[rootI] < rank[rootJ]) {
                    parent[rootI] = rootJ;
                    size[rootJ] += size[rootI];
                } else if (rank[rootI] > rank[rootJ]) {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                } else {
                    parent[rootJ] = rootI;
                    size[rootI] += size[rootJ];
                    rank[rootI]++;
                }
            }
        }

        public int getSize(int i) {
            return size[find(i)];
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        List<String[]> edges = new ArrayList<>();
        Map<String, Integer> siteToId = new HashMap<>();

        // Считываем пары сайтов до строки "end"
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.equalsIgnoreCase("end") || line.isEmpty()) {
                break;
            }
            int plusIndex = line.indexOf('+');
            if (plusIndex != -1) {
                String site1 = line.substring(0, plusIndex);
                String site2 = line.substring(plusIndex + 1);
                edges.add(new String[]{site1, site2});

                siteToId.putIfAbsent(site1, siteToId.size());
                siteToId.putIfAbsent(site2, siteToId.size());
            }
        }

        int n = siteToId.size();
        DSU dsu = new DSU(n);

        // Объединяем сайты
        for (String[] edge : edges) {
            int id1 = siteToId.get(edge[0]);
            int id2 = siteToId.get(edge[1]);
            dsu.union(id1, id2);
        }

        // Собираем размеры уникальных кластеров
        List<Integer> clusterSizes = new ArrayList<>();
        boolean[] counted = new boolean[n];
        for (int i = 0; i < n; i++) {
            int root = dsu.find(i);
            if (!counted[root]) {
                counted[root] = true;
                clusterSizes.add(dsu.getSize(root));
            }
        }

        // Сортируем размеры по убыванию в соответствии с примером
        clusterSizes.sort(Collections.reverseOrder());

        // Выводим результат через пробел
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) {
                output.append(" ");
            }
            output.append(clusterSizes.get(i));
        }
        System.out.println(output);
    }
}
