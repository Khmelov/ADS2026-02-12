package by.it.group510902.karcheuski.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            return;
        }

        Set<String> allVertices = new TreeSet<>();
        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;

            String from = parts[0].trim();
            String to = parts[1].trim();

            allVertices.add(from);
            allVertices.add(to);
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);

            adj.computeIfAbsent(from, k -> new HashSet<>()).add(to);
        }

        for (String from : adj.keySet()) {
            for (String to : adj.get(from)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (String v : allVertices) {
            if (inDegree.get(v) == 0) {
                pq.add(v);
            }
        }

        List<String> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            String v = pq.poll();
            result.add(v);

            if (adj.containsKey(v)) {
                for (String neighbor : adj.get(v)) {
                    inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                    if (inDegree.get(neighbor) == 0) {
                        pq.add(neighbor);
                    }
                }
            }
        }

        if (result.size() != allVertices.size()) {
            return; // Граф содержит цикл
        }

        for (int i = 0; i < result.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result.get(i));
        }
        System.out.println();
    }
}
