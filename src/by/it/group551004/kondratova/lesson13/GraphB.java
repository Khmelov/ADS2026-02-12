package by.it.group551004.kondratova.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        scanner.close();

        Map<Integer, Set<Integer>> adj = new TreeMap<>();
        Map<Integer, Integer> inDegree = new TreeMap<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            int u = Integer.parseInt(parts[0].trim());
            int v = Integer.parseInt(parts[1].trim());

            adj.computeIfAbsent(u, k -> new TreeSet<>()).add(v);
            adj.computeIfAbsent(v, k -> new TreeSet<>());
            inDegree.putIfAbsent(u, 0);
            inDegree.merge(v, 1, Integer::sum);
        }

        // Алгоритм Кана: если удалось обработать все вершины — цикла нет
        Deque<Integer> queue = new ArrayDeque<>();
        for (Map.Entry<Integer, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) queue.offer(e.getKey());
        }

        int processed = 0;
        while (!queue.isEmpty()) {
            int u = queue.poll();
            processed++;
            for (int v : adj.getOrDefault(u, Collections.emptySet())) {
                int deg = inDegree.get(v) - 1;
                inDegree.put(v, deg);
                if (deg == 0) queue.offer(v);
            }
        }

        System.out.println(processed == inDegree.size() ? "no" : "yes");
    }
}