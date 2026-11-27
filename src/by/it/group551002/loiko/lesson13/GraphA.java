package by.it.group551002.loiko.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        // Используем String вместо Integer, чтобы поддерживать и цифры, и буквы
        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();

        // Парсим строку вида "0 -> 2, 1 -> 3" или "A -> B, B -> C"
        String[] edges = input.split(", ");
        for (String edge : edges) {
            String[] parts = edge.split(" -> ");
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.putIfAbsent(u, new ArrayList<>());
            adj.putIfAbsent(v, new ArrayList<>());
            indegree.putIfAbsent(u, 0);
            indegree.putIfAbsent(v, 0);

            adj.get(u).add(v);
            indegree.put(v, indegree.get(v) + 1);
        }

        // PriorityQueue автоматически сортирует строки лексикографически
        PriorityQueue<String> queue = new PriorityQueue<>();

        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.offer(entry.getKey());
            }
        }

        List<String> result = new ArrayList<>();

        while (!queue.isEmpty()) {
            String u = queue.poll();
            result.add(u);

            List<String> neighbors = adj.getOrDefault(u, Collections.emptyList());
            for (String v : neighbors) {
                int newIndegree = indegree.get(v) - 1;
                indegree.put(v, newIndegree);

                if (newIndegree == 0) {
                    queue.offer(v);
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}