
package by.it.group510902.yantsukevich.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // Построение графа
        for (String edge : input.split(", ")) {
            String[] vertices = edge.split(" -> ");

            String from = vertices[0];
            String to = vertices[1];

            graph.computeIfAbsent(from, k -> new ArrayList<>());
            graph.computeIfAbsent(to, k -> new ArrayList<>());

            graph.get(from).add(to);

            inDegree.putIfAbsent(from, 0);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }

        // Добавление независимых вершин в очередь
        PriorityQueue<String> queue = new PriorityQueue<>();

        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        // Топологическая сортировка
        List<String> result = new ArrayList<>();

        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);

            for (String next : graph.get(current)) {
                inDegree.put(next, inDegree.get(next) - 1);

                if (inDegree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }

            for (String vertex : result) {
                System.out.print(vertex + " ");
            }
    }
}
