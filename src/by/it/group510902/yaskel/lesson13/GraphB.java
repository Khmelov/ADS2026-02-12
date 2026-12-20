package by.it.group510902.yaskel.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        if (!line.isEmpty()) {
            for (String part : line.split(",")) {
                String[] edge = part.split("->");
                if (edge.length != 2) {
                    System.out.println("Ошибка формата: " + part.trim());
                    return;
                }
                String from = edge[0].trim();
                String to = edge[1].trim();

                adj.computeIfAbsent(from, k -> new HashSet<>());
                adj.computeIfAbsent(to, k -> new HashSet<>());
                inDegree.putIfAbsent(from, 0);
                inDegree.putIfAbsent(to, 0);

                // дубликаты рёбер не увеличивают степень повторно
                if (adj.get(from).add(to)) {
                    inDegree.merge(to, 1, Integer::sum);
                }
            }
        }

        // алгоритм Кана: если удалось обработать не все вершины, то есть цикл
        Deque<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }

        int processed = 0;
        while (!queue.isEmpty()) {
            String v = queue.poll();
            processed++;
            for (String next : adj.get(v)) {
                if (inDegree.merge(next, -1, Integer::sum) == 0) {
                    queue.add(next);
                }
            }
        }

        System.out.println(processed != adj.size() ? "yes" : "no");
    }
}