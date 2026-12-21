package by.it.group510901.gur.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        Map<String, List<String>> adj = new HashMap<>();
        Set<String> allNodes = new HashSet<>();
        Map<String, Integer> state = new HashMap<>();
        boolean[] hasCycle = new boolean[1];

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            String from = parts[0];
            String to = parts[1];
            allNodes.add(from);
            allNodes.add(to);
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        }

        for (String node : allNodes) {
            state.put(node, 0);
        }

        for (String node : allNodes) {
            if (state.get(node) == 0) {
                dfs(node, adj, state, hasCycle);
            }
        }

        System.out.println(hasCycle[0] ? "yes" : "no");
    }

    static void dfs(String node, Map<String, List<String>> adj, Map<String, Integer> state, boolean[] hasCycle) {
        if (hasCycle[0]) return;
        state.put(node, 1);
        if (adj.containsKey(node)) {
            for (String neighbor : adj.get(node)) {
                if (state.get(neighbor) == 1) {
                    hasCycle[0] = true;
                    return;
                }
                if (state.get(neighbor) == 0) {
                    dfs(neighbor, adj, state, hasCycle);
                    if (hasCycle[0]) return;
                }
            }
        }
        state.put(node, 2);
    }
}