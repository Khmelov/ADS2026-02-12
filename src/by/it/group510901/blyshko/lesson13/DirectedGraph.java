package by.it.group510901.blyshko.lesson13;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

final class DirectedGraph {
    final Map<String, Set<String>> edges = new TreeMap<>();

    static DirectedGraph read() throws IOException {
        DirectedGraph graph = new DirectedGraph();
        String line = new BufferedReader(new InputStreamReader(System.in)).readLine();
        if (line == null || line.isBlank()) return graph;
        for (String edge : line.split(",")) {
            String[] vertices = edge.trim().split("\\s*->\\s*");
            if (vertices.length != 2) throw new IllegalArgumentException("Invalid edge: " + edge);
            String from = vertices[0].trim();
            String to = vertices[1].trim();
            graph.edges.computeIfAbsent(from, key -> new TreeSet<>()).add(to);
            graph.edges.computeIfAbsent(to, key -> new TreeSet<>());
        }
        return graph;
    }

    List<String> topologicalOrder() {
        Map<String, Integer> inDegree = new HashMap<>();
        for (String vertex : edges.keySet()) inDegree.put(vertex, 0);
        for (Set<String> neighbors : edges.values()) {
            for (String vertex : neighbors) inDegree.put(vertex, inDegree.get(vertex) + 1);
        }
        PriorityQueue<String> ready = new PriorityQueue<>();
        for (String vertex : edges.keySet()) if (inDegree.get(vertex) == 0) ready.add(vertex);
        List<String> result = new ArrayList<>();
        while (!ready.isEmpty()) {
            String vertex = ready.remove();
            result.add(vertex);
            for (String neighbor : edges.get(vertex)) {
                int remaining = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, remaining);
                if (remaining == 0) ready.add(neighbor);
            }
        }
        return result;
    }
}
