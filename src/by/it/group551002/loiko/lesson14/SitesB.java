package by.it.group551002.loiko.lesson14;

import java.util.*;

public class SitesB {

    static class DSU {
        int[] parent;
        int[] rank;
        int[] size;

        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            size = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
                size[i] = 1;
            }
        }

        // Эвристика 1: Сжатие путей (Path Compression)
        int find(int i) {
            if (parent[i] == i) {
                return i;
            }
            return parent[i] = find(parent[i]);
        }

        // Эвристика 2: Объединение по рангу (Union by Rank)
        void union(int i, int j) {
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
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Словарь для присвоения ID каждому уникальному сайту
        Map<String, Integer> siteToId = new HashMap<>();

        // Списки для хранения связей (пар сайтов), чтобы потом их объединить
        List<int[]> edges = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end") || line.isEmpty()) {
                break;
            }

            String[] parts = line.split("\\+");
            if (parts.length < 2) continue;

            String siteA = parts[0].trim();
            String siteB = parts[1].trim();

            // Если сайта еще нет в словаре, добавляем ему новый ID
            if (!siteToId.containsKey(siteA)) {
                siteToId.put(siteA, siteToId.size());
            }
            if (!siteToId.containsKey(siteB)) {
                siteToId.put(siteB, siteToId.size());
            }

            int idA = siteToId.get(siteA);
            int idB = siteToId.get(siteB);

            // Сохраняем связь (включая связь с самим собой, DSU это переживет)
            edges.add(new int[]{idA, idB});
        }

        int n = siteToId.size();
        if (n == 0) {
            System.out.println();
            return;
        }

        DSU dsu = new DSU(n);

        // Объединяем сайты на основе связей
        for (int[] edge : edges) {
            dsu.union(edge[0], edge[1]);
        }

        // Собираем размеры кластеров
        List<Integer> clusterSizes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (dsu.find(i) == i) {
                clusterSizes.add(dsu.size[i]);
            }
        }

        // Сортируем по убыванию (судя по примеру вывода: 5 3 2 2 2 2)
        Collections.sort(clusterSizes, Collections.reverseOrder());

        // Выводим через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < clusterSizes.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(clusterSizes.get(i));
        }
        System.out.println(sb.toString());
    }
}