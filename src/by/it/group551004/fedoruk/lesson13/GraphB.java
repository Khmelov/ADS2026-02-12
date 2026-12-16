package by.it.group551004.fedoruk.lesson13;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class GraphB {

    public static void main(String[] args) {
        String line = new Scanner(System.in).nextLine();

        Map<String, Set<String>> graph = new HashMap<>();
        for (String edge : line.split(",")) {
            String[] vertices = edge.split("->");
            String from = vertices[0].trim();
            String to = vertices[1].trim();
            graph.computeIfAbsent(from, k -> new HashSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new HashSet<>());
        }

        Set<String> onPath = new HashSet<>();
        Set<String> finished = new HashSet<>();
        boolean cycle = false;
        for (String vertex : graph.keySet()) {
            if (hasCycle(vertex, graph, onPath, finished)) {
                cycle = true;
                break;
            }
        }

        System.out.println(cycle ? "yes" : "no");
    }

    private static boolean hasCycle(String vertex, Map<String, Set<String>> graph,
                                    Set<String> onPath, Set<String> finished) {
        if (onPath.contains(vertex)) {
            return true;
        }
        if (finished.contains(vertex)) {
            return false;
        }
        onPath.add(vertex);
        for (String next : graph.get(vertex)) {
            if (hasCycle(next, graph, onPath, finished)) {
                return true;
            }
        }
        onPath.remove(vertex);
        finished.add(vertex);
        return false;
    }
}
