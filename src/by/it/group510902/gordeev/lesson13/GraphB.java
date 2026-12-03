package by.it.group510902.gordeev.lesson13;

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

        //список смежности
        Map<String, Set<String>> adj = new HashMap<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) {
                continue;
            }
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.putIfAbsent(u, new HashSet<>());
            adj.putIfAbsent(v, new HashSet<>());
            adj.get(u).add(v);
        }

        //состояния наших вершин
        Map<String, Integer> state = new HashMap<>();
        boolean hasCycle = false;

        for (String vertex : adj.keySet()) {
            if (state.getOrDefault(vertex, 0) == 0) {
                if (dfs(vertex, adj, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String u, Map<String, Set<String>> adj, Map<String, Integer> state) {
        state.put(u, 1);

        for (String v : adj.get(u)) {
            int vState = state.getOrDefault(v, 0);
            if (vState == 1) {
                return true;
            }
            if (vState == 0 && dfs(v, adj, state)) {
                return true;
            }
        }

        state.put(u, 2);
        return false;
    }
}