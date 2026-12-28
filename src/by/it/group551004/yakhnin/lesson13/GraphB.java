package by.it.group551004.yakhnin.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine().trim();
        sc.close();

        Map<Integer, List<Integer>> adj = new HashMap<>();
        Set<Integer> nodes = new HashSet<>();

        if (!line.isEmpty()) {
            String[] parts = line.split(",");
            for (String part : parts) {
                String[] lr = part.trim().split("->");
                int u = Integer.parseInt(lr[0].trim());
                int v = Integer.parseInt(lr[1].trim());
                nodes.add(u);
                nodes.add(v);
                adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
                adj.computeIfAbsent(v, k -> new ArrayList<>());
            }
        }

        Set<Integer> visited = new HashSet<>();
        Set<Integer> inStack = new HashSet<>();
        boolean hasCycle = false;

        for (int node : nodes) {
            if (!visited.contains(node)) {
                if (dfs(node, adj, visited, inStack)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(int u, Map<Integer, List<Integer>> adj,
                               Set<Integer> visited, Set<Integer> inStack) {
        visited.add(u);
        inStack.add(u);
        for (int v : adj.getOrDefault(u, Collections.emptyList())) {
            if (!visited.contains(v)) {
                if (dfs(v, adj, visited, inStack)) return true;
            } else if (inStack.contains(v)) {
                return true;
            }
        }
        inStack.remove(u);
        return false;
    }
}
