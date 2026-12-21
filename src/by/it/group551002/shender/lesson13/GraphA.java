package by.it.group551002.shender.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return;

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            adj.putIfAbsent(v, new ArrayList<>());

            inDegree.putIfAbsent(u, 0);
            inDegree.put(v, inDegree.getOrDefault(v, 0) + 1);
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                pq.offer(entry.getKey());
            }
        }

        StringBuilder result = new StringBuilder();
        while (!pq.isEmpty()) {
            String u = pq.poll();
            if (result.length() > 0) result.append(" ");
            result.append(u);

            for (String v : adj.get(u)) {
                int newDeg = inDegree.get(v) - 1;
                inDegree.put(v, newDeg);
                if (newDeg == 0) {
                    pq.offer(v);
                }
            }
        }

        System.out.println(result);
    }
}
