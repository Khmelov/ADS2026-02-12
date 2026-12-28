// SitesB.java
package by.it.group510902.mikhnovets.lesson14;

import java.util.*;

public class SitesB {
    private static int[] parent;
    private static int[] rank;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Map<String, Integer> idMap = new HashMap<>();
        List<int[]> edges = new ArrayList<>();

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.equals("end")) {
                break;
            }
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\+");
            if (parts.length < 2) {
                continue;
            }
            String site1 = parts[0].trim();
            String site2 = parts[1].trim();

            if (!idMap.containsKey(site1)) { //выдача айди
                idMap.put(site1, idMap.size());
            }
            if (!idMap.containsKey(site2)) {
                idMap.put(site2, idMap.size());
            }

            edges.add(new int[]{idMap.get(site1), idMap.get(site2)}); //просто массив чисел рядом с доменом
        }

        int n = idMap.size(); //кол во сайтов
        parent = new int[n];
        rank = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i; //каждый сам себе родитель
            rank[i] = 0;
        }

        for (int[] edge : edges) { //объединение в кластер
            union(edge[0], edge[1]);
        }

        Map<Integer, Integer> clusterSizes = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int root = find(i);
            clusterSizes.put(root, clusterSizes.getOrDefault(root, 0) + 1); //увелич счётчик для корня
        }

        List<Integer> sizes = new ArrayList<>(clusterSizes.values());
        sizes.sort(Collections.reverseOrder());

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sizes.size(); i++) {
            if (i > 0) {
                sb.append(" ");
            }
            sb.append(sizes.get(i));
        }
        System.out.println(sb.toString());
    }

    private static int find(int x) {
        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }
        return parent[x];
    }

    private static void union(int x, int y) {
        int rootX = find(x);
        int rootY = find(y);
        if (rootX != rootY) {
            if (rank[rootX] < rank[rootY]) {
                parent[rootX] = rootY;
            } else if (rank[rootX] > rank[rootY]) {
                parent[rootY] = rootX;
            } else {
                parent[rootY] = rootX;
                rank[rootX]++;
            }
        }
    }
}