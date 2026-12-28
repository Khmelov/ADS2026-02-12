package by.it.group551002.potyagov.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphA {

    public static void main(String[] args) throws Exception {
        String line;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            line = reader.readLine();
        }
        if (line == null || line.isBlank()) {
            System.out.println();
            return;
        }
        Map<String, Set<String>> adjacency = new TreeMap<>();
        for (String part : line.split(",")) {
            String[] halves = part.split("->");
            if (halves.length != 2) {
                continue;
            }
            String from = halves[0].trim();
            String to = halves[1].trim();
            adjacency.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            adjacency.putIfAbsent(to, new TreeSet<>());
        }
        Map<String, Integer> inDegree = new HashMap<>();
        for (String vertex : adjacency.keySet()) {
            inDegree.put(vertex, 0);
        }
        for (Set<String> targets : adjacency.values()) {
            for (String target : targets) {
                inDegree.merge(target, 1, Integer::sum);
            }
        }
        TreeSet<String> ready = new TreeSet<>();
        for (String vertex : adjacency.keySet()) {
            if (inDegree.get(vertex) == 0) {
                ready.add(vertex);
            }
        }
        StringBuilder out = new StringBuilder();
        boolean first = true;
        while (!ready.isEmpty()) {
            String vertex = ready.pollFirst();
            if (!first) {
                out.append(' ');
            }
            first = false;
            out.append(vertex);
            for (String target : adjacency.get(vertex)) {
                int left = inDegree.merge(target, -1, Integer::sum);
                if (left == 0) {
                    ready.add(target);
                }
            }
        }
        System.out.println(out);
    }
}
