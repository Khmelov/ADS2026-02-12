package by.it.group551004.kondratova.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        scanner.close();

        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            Set<String> set = adj.computeIfAbsent(u, k -> new TreeSet<>());
            adj.computeIfAbsent(v, k -> new TreeSet<>());
            inDegree.putIfAbsent(u, 0);
            inDegree.putIfAbsent(v, 0);

            if (set.add(v)) {           // защита от дубликатов рёбер
                inDegree.merge(v, 1, Integer::sum);
            }
        }

        PriorityQueue<String> ready = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) ready.offer(e.getKey());
        }

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String u = ready.poll();
            order.add(u);
            for (String v : adj.getOrDefault(u, Collections.emptySet())) {
                int deg = inDegree.get(v) - 1;
                inDegree.put(v, deg);
                if (deg == 0) ready.offer(v);
            }
        }

        System.out.println(String.join(" ", order));
    }
}