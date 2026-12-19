package by.it.group551002.mazin.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;


        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // Разбиваем входную строку по запятым
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();

                adj.putIfAbsent(u, new ArrayList<>());
                adj.putIfAbsent(v, new ArrayList<>());
                inDegree.putIfAbsent(u, 0);
                inDegree.putIfAbsent(v, 0);

                // Добавляем ребро u -> v
                adj.get(u).add(v);
                inDegree.put(v, inDegree.get(v) + 1);
            }
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                pq.offer(entry.getKey());
            }
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            String current = pq.poll();
            result.add(current);

            for (String neighbor : adj.get(current)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    pq.offer(neighbor);
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}

