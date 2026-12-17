package by.it.group510901.halavachou.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) {
            System.out.println("no");
            return;
        }

        String line = sc.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<Integer, List<Integer>> adj = new HashMap<>();
        String[] edges = line.split(",");

        for (String edge : edges) {
            String[] parts = edge.split("->");
            int u = Integer.parseInt(parts[0].trim());
            int v = Integer.parseInt(parts[1].trim());

            if (!adj.containsKey(u)) {
                adj.put(u, new ArrayList<>());
            }
            if (!adj.containsKey(v)) {
                adj.put(v, new ArrayList<>());
            }
            adj.get(u).add(v);
        }

        Map<Integer, Integer> state = new HashMap<>();
        boolean cycle = false;

        for (int node : adj.keySet()) {
            if (state.getOrDefault(node, 0) == 0) {
                if (dfs(node, adj, state)) {
                    cycle = true;
                    break;
                }
            }
        }

        if (cycle) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }

    static boolean dfs(int u, Map<Integer, List<Integer>> adj, Map<Integer, Integer> state) {
        state.put(u, 1);

        for (int next : adj.get(u)) {
            int nextState = state.getOrDefault(next, 0);
            if (nextState == 1) {
                return true;
            }
            if (nextState == 0 && dfs(next, adj, state)) {
                return true;
            }
        }

        state.put(u, 2);
        return false;
    }
}


