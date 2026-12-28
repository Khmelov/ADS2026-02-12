package by.it.group551002.zolotenkov.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine() : "";

        Map<String, List<String>> adj = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            String from = parts[0].trim();
            String to = parts[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;

            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            adj.computeIfAbsent(to, k -> new ArrayList<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.merge(to, 1, Integer::sum);
        }


        PriorityQueue<String> ready = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) ready.add(e.getKey());
        }

        StringBuilder result = new StringBuilder();
        while (!ready.isEmpty()) {
            String v = ready.poll();
            if (result.length() > 0) result.append(' ');
            result.append(v);
            for (String u : adj.get(v)) {
                if (inDegree.merge(u, -1, Integer::sum) == 0) {
                    ready.add(u);
                }
            }
        }
        System.out.println(result);
    }
}

