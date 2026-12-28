package by.it.group510901.gur.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Set<String> allNodes = new HashSet<>();

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            String from = parts[0];
            String to = parts[1];

            allNodes.add(from);
            allNodes.add(to);

            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }

        for (String node : allNodes) {
            inDegree.putIfAbsent(node, 0);
        }

        PriorityQueue<String> pq = new PriorityQueue<>();

        for (String node : allNodes) {
            if (inDegree.get(node) == 0) {
                pq.add(node);
            }
        }

        List<String> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            String current = pq.poll();
            result.add(current);

            if (adj.containsKey(current)) {
                for (String neighbor : adj.get(current)) {
                    inDegree.put(neighbor, inDegree.get(neighbor) - 1);

                    if (inDegree.get(neighbor) == 0) {
                        pq.add(neighbor);
                    }
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}