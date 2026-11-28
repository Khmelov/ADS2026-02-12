package by.it.group551002.mazin.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }


        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> state = new HashMap<>();

        // Разбиваем входную строку по запятым
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();

                adj.putIfAbsent(u, new ArrayList<>());
                adj.putIfAbsent(v, new ArrayList<>());
                state.putIfAbsent(u, 0);
                state.putIfAbsent(v, 0);

                adj.get(u).add(v);
            }
        }

        boolean hasCycle = false;
        for (String node : adj.keySet()) {
            if (state.get(node) == 0) {
                if (dfs(node, adj, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String current, Map<String, List<String>> adj, Map<String, Integer> state) {
        state.put(current, 1);

        for (String neighbor : adj.get(current)) {
            int neighborState = state.get(neighbor);
            if (neighborState == 1) {
                return true;
            }

            if (neighborState == 0) {
                if (dfs(neighbor, adj, state)) {
                    return true;
                }
            }
        }

        state.put(current, 2);
        return false;
    }
}

