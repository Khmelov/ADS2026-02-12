package by.it.group510902.manko.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";
        if (line.isEmpty()) return;

        // Собираем все вершины и рёбра
        TreeSet<String> vertices = new TreeSet<>();
        List<String[]> edges = new ArrayList<>();
        for (String part : line.split(",")) {
            String[] ab = part.split("->");
            String a = ab[0].trim();
            String b = ab[1].trim();
            vertices.add(a);
            vertices.add(b);
            edges.add(new String[]{a, b});
        }

        // Индексы
        Map<String, Integer> idx = new HashMap<>();
        List<String> names = new ArrayList<>(vertices);
        for (int i = 0; i < names.size(); i++) idx.put(names.get(i), i);

        int n = names.size();
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        int[] indeg = new int[n];
        for (String[] e : edges) {
            int u = idx.get(e[0]), v = idx.get(e[1]);
            adj.get(u).add(v);
            indeg[v]++;
        }

        // Кан с приоритетом по имени (лексикографический порядок)
        PriorityQueue<String> pq = new PriorityQueue<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) pq.add(names.get(i));

        List<String> order = new ArrayList<>();
        while (!pq.isEmpty()) {
            String u = pq.poll();
            order.add(u);
            int ui = idx.get(u);
            for (int v : adj.get(ui)) {
                if (--indeg[v] == 0) pq.add(names.get(v));
            }
        }

        System.out.println(String.join(" ", order));
    }
}