package by.it.group551004.fedkovich.lesson13;

import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphB {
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

        int total = indeg.size();
        int processed = 0;
        Queue<String> q = new LinkedList<>();
        for (String v : indeg.keySet()) {
            if (indeg.get(v) == 0)
                q.offer(v);
        }

        while (!q.isEmpty()) {
            String v = q.poll();
            processed++;
            for (String nei : adj.getOrDefault(v, Collections.emptySet())) {
                indeg.put(nei, indeg.get(nei) - 1);
                if (indeg.get(nei) == 0)
                    q.offer(nei);
            }
        }

        System.out.println(processed == total ? "no" : "yes");
    }
}
