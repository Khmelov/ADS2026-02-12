package lesson13;

import java.util.*;

public class GraphB {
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

        Deque<String> queue = new ArrayDeque<>();
        for (String vertex : graph.keySet())
            if (indegree.get(vertex) == 0) queue.add(vertex);

        int processed = 0;
        while (!queue.isEmpty()) {
            String vertex = queue.removeFirst();
            processed++;
            for (String next : graph.get(vertex)) {
                int degree = indegree.get(next) - 1;
                indegree.put(next, degree);
                if (degree == 0) queue.addLast(next);
            }
        }
        // If not every vertex can be removed, the graph contains a cycle.
        System.out.println(processed == graph.size() ? "no" : "yes");
    }
}
// проверяю наличие циклов в графе.