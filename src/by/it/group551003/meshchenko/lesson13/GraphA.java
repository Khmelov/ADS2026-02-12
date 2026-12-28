package by.it.group551003.meshchenko.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";

        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Integer> indegree = new TreeMap<>();

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] edge = part.split("->");
            if (edge.length < 2) continue;
            String from = edge[0].trim();
            String to = edge[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;

            indegree.putIfAbsent(from, 0);
            indegree.putIfAbsent(to, 0);
            if (adj.computeIfAbsent(from, k -> new TreeSet<>()).add(to)) {
                indegree.merge(to, 1, Integer::sum);
            }
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : indegree.entrySet()) {
            if (e.getValue() == 0) pq.add(e.getKey());
        }

        List<String> order = new ArrayList<>();
        while (!pq.isEmpty()) {
            String u = pq.poll();
            order.add(u);
            for (String v : adj.getOrDefault(u, Collections.emptySet())) {
                int newDeg = indegree.get(v) - 1;
                indegree.put(v, newDeg);
                if (newDeg == 0) pq.add(v);
            }
        }

        System.out.println(String.join(" ", order));
    }
}