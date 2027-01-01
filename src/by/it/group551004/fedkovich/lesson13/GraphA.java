package by.it.group551004.fedkovich.lesson13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";

        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Integer> indeg = new TreeMap<>();

        if (!line.isEmpty()) {
            for (String edge : line.split(",")) {
                String[] parts = edge.trim().split("->");
                if (parts.length != 2)
                    continue;
                String from = parts[0].trim();
                String to = parts[1].trim();
                adj.computeIfAbsent(from, k -> new TreeSet<>());
                adj.computeIfAbsent(to, k -> new TreeSet<>());
                indeg.putIfAbsent(from, 0);
                indeg.putIfAbsent(to, 0);
                if (adj.get(from).add(to)) {
                    indeg.put(to, indeg.get(to) + 1);
                }
            }
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (String v : indeg.keySet()) {
            if (indeg.get(v) == 0)
                pq.offer(v);
        }

        List<String> order = new ArrayList<>();
        while (!pq.isEmpty()) {
            String v = pq.poll();
            order.add(v);
            for (String nei : adj.getOrDefault(v, Collections.emptySet())) {
                indeg.put(nei, indeg.get(nei) - 1);
                if (indeg.get(nei) == 0)
                    pq.offer(nei);
            }
        }

        System.out.println(String.join(" ", order));
    }
}
