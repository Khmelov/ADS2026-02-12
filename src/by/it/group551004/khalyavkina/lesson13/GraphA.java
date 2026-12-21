package lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();
        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();

        if (!input.isEmpty()) {
            for (String edge : input.split(",")) {
                String[] pair = edge.trim().split("\\s*->\\s*");
                String from = pair[0].trim(), to = pair[1].trim();
                graph.putIfAbsent(from, new HashSet<>());
                graph.putIfAbsent(to, new HashSet<>());
                indegree.putIfAbsent(from, 0);
                indegree.putIfAbsent(to, 0);
                if (graph.get(from).add(to))
                    indegree.put(to, indegree.get(to) + 1);
            }
        }

        // Among available vertices, choose the lexicographically smallest.
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String vertex : graph.keySet())
            if (indegree.get(vertex) == 0) queue.add(vertex);

        StringJoiner result = new StringJoiner(" ");
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            result.add(vertex);
            for (String next : graph.get(vertex)) {
                int degree = indegree.get(next) - 1;
                indegree.put(next, degree);
                if (degree == 0) queue.add(next);
            }
        }
        System.out.println(result);
    }
}
// выполняю топологическую сортировку вершин.