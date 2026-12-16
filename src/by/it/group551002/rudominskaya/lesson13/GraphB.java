package by.it.group551002.rudominskaya.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, List<String>> adj = new HashMap<>();
        Set<String> vertices = new HashSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) {
                continue;
            }
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            vertices.add(u);
            vertices.add(v);
        }

        Map<String, Integer> state = new HashMap<>();
        boolean hasCycle = false;

        for (String v : vertices) {
            if (state.getOrDefault(v, 0) == 0) {
                if (dfs(v, adj, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String u, Map<String, List<String>> adj, Map<String, Integer> state) {
        state.put(u, 1);

        List<String> neighbors = adj.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                int vState = state.getOrDefault(v, 0);
                if (vState == 1) {
                    return true;
                }
                if (vState == 0 && dfs(v, adj, state)) {
                    return true;
                }
            }
        }

        state.put(u, 2);
        return false;
    }
}
