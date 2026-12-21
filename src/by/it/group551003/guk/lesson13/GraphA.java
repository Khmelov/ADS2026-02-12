package by.it.group551003.guk.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine().trim();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        String[] edges = input.split(",\\s*");

        for (String edge : edges) {
            edge = edge.trim();
            if (edge.isEmpty()) continue;

            String[] parts = edge.split("\\s*->\\s*");
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            graph.computeIfAbsent(to, k -> new ArrayList<>());

            inDegree.put(from, inDegree.getOrDefault(from, 0));
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }


        PriorityQueue<String> pq = new PriorityQueue<>();

        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                pq.offer(entry.getKey());
            }
        }

        List<String> result = new ArrayList<>();

        while (!pq.isEmpty()) {
            String node = pq.poll();
            result.add(node);

            for (String neighbor : graph.getOrDefault(node, Collections.emptyList())) {
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);
                if (newDegree == 0) {
                    pq.offer(neighbor);
                }
            }
        }

        System.out.println(String.join(" ", result));

        scanner.close();
    }
}