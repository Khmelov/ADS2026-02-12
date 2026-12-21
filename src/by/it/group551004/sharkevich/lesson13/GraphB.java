package by.it.group551004.sharkevich.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine().trim();

        Set<String> vertices = new LinkedHashSet<>();
        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // Разбор строки вида: "1 -> 2, 1 -> 3, 2 -> 3"
        if (!line.isEmpty()) {
            for (String edge : line.split(",")) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                vertices.add(from);
                vertices.add(to);

                adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                inDegree.merge(to, 1, Integer::sum);
            }
        }

        for (String v : vertices) {
            inDegree.putIfAbsent(v, 0);
        }

        // Алгоритм Кана: если удалось обработать не все вершины — есть цикл
        Deque<String> queue = new ArrayDeque<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) {
                queue.offer(v);
            }
        }

        int processed = 0;

        while (!queue.isEmpty()) {
            String v = queue.poll();
            processed++;

            for (String next : adj.getOrDefault(v, Collections.emptyList())) {
                int deg = inDegree.get(next) - 1;
                inDegree.put(next, deg);
                if (deg == 0) {
                    queue.offer(next);
                }
            }
        }

        if (processed < vertices.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}