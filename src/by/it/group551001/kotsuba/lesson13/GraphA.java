package by.it.group551001.kotsuba.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        Map<String, Set<String>> graph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.computeIfAbsent(from, k -> new HashSet<>()).add(to);
            }
        }

        Map<String, Integer> inDegree = new HashMap<>();
        for (String v : allVertices) {
            inDegree.put(v, 0);
        }
        for (Set<String> neighbors : graph.values()) {
            for (String to : neighbors) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (String v : allVertices) {
            if (inDegree.get(v) == 0) {
                pq.offer(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            String current = pq.poll();
            result.add(current);

            Set<String> neighbors = graph.get(current);
            if (neighbors != null) {
                for (String neighbor : neighbors) {
                    inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                    if (inDegree.get(neighbor) == 0) {
                        pq.offer(neighbor);
                    }
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}