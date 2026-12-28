package by.it.group510902.mikhnovets.lesson13;

import java.util.*;

public class GraphB {

    private static final int WHITE = 0;
    private static final int GRAY = 1;
    private static final int BLACK = 2;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        Map<String, Set<String>> graph = parseGraph(line);
        System.out.println(hasCycle(graph) ? "yes" : "no");
    }

    static Map<String, Set<String>> parseGraph(String line) {
        Map<String, Set<String>> graph = new TreeMap<>();
        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());
        }
        return graph;
    }

    static boolean hasCycle(Map<String, Set<String>> graph) {
        Map<String, Integer> color = new HashMap<>();
        for (String v : graph.keySet()) {
            color.put(v, WHITE);
        }
        for (String v : graph.keySet()) {
            if (color.get(v) == WHITE && dfs(v, graph, color)) {
                return true;
            }
        }
        return false;
    }

    private static boolean dfs(String v, Map<String, Set<String>> graph,
                               Map<String, Integer> color) {
        color.put(v, GRAY);
        for (String to : graph.get(v)) {
            int c = color.get(to);
            if (c == GRAY) {
                return true;
            }
            if (c == WHITE && dfs(to, graph, color)) {
                return true;
            }
        }
        color.put(v, BLACK);
        return false;
    }
}