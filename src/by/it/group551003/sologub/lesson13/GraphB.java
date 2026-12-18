package by.it.group551003.sologub.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class GraphB {

    private static final int UNVISITED = 0;
    private static final int VISITING = 1;
    private static final int VISITED = 2;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        scanner.close();

        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, List<String>> adj = new HashMap<>();
        Set<String> vertices = new HashSet<>();

        for (String rawEdge : input.split(",")) {
            String edge = rawEdge.trim();
            if (edge.isEmpty()) {
                continue;
            }
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();

            vertices.add(from);
            vertices.add(to);
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        }

        Map<String, Integer> state = new HashMap<>();
        for (String v : vertices) {
            state.put(v, UNVISITED);
        }

        boolean hasCycle = false;
        for (String v : vertices) {
            if (state.get(v) == UNVISITED && dfsHasCycle(v, adj, state)) {
                hasCycle = true;
                break;
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfsHasCycle(String current, Map<String, List<String>> adj, Map<String, Integer> state) {
        state.put(current, VISITING);

        for (String next : adj.getOrDefault(current, List.of())) {
            int nextState = state.getOrDefault(next, UNVISITED);
            if (nextState == VISITING) {
                return true;
            }
            if (nextState == UNVISITED && dfsHasCycle(next, adj, state)) {
                return true;
            }
        }

        state.put(current, VISITED);
        return false;
    }
}