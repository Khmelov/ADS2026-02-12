package by.it.group551004.yakhnin.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        Map<String, Set<String>> graph = new TreeMap<>();
        Set<String> allVertices = new TreeSet<>();

        if (!input.trim().isEmpty()) {
            for (String edge : input.split(",\\s*")) {
                String[] parts = edge.split("\\s*->\\s*");
                if (parts.length == 2) {
                    String from = parts[0].trim();
                    String to = parts[1].trim();
                    allVertices.add(from);
                    allVertices.add(to);
                    graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
                    graph.computeIfAbsent(to, k -> new TreeSet<>());
                }
            }
        }

        Map<String, Integer> inDegree = new TreeMap<>();
        for (String v : allVertices) inDegree.put(v, 0);
        for (String from : graph.keySet())
            for (String to : graph.get(from))
                inDegree.put(to, inDegree.get(to) + 1);

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : allVertices)
            if (inDegree.get(v) == 0) queue.offer(v);

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String cur = queue.poll();
            result.add(cur);
            for (String next : graph.getOrDefault(cur, Collections.emptySet())) {
                inDegree.put(next, inDegree.get(next) - 1);
                if (inDegree.get(next) == 0) queue.offer(next);
            }
        }

        System.out.println(String.join(" ", result));
        scanner.close();
    }
}