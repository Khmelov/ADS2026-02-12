package by.it.group551004.yurkovich.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            System.out.println("no");
            return;
        }
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, List<String>> adj = new HashMap<>();
        for (String rawEdge : line.split(",")) {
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
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            adj.putIfAbsent(to, new ArrayList<>());
        }

        Map<String, Integer> state = new HashMap<>();
        boolean cycleFound = false;
        for (String node : adj.keySet()) {
            if (state.getOrDefault(node, 0) == 0) {
                if (hasCycle(node, adj, state)) {
                    cycleFound = true;
                    break;
                }
            }
        }

        System.out.println(cycleFound ? "yes" : "no");
    }

    private static boolean hasCycle(String node, Map<String, List<String>> adj, Map<String, Integer> state) {
        state.put(node, 1);
        for (String next : adj.getOrDefault(node, Collections.emptyList())) {
            int nextState = state.getOrDefault(next, 0);
            if (nextState == 1) {
                return true;
            }
            if (nextState == 0 && hasCycle(next, adj, state)) {
                return true;
            }
        }
        state.put(node, 2);
        return false;
    }
}
