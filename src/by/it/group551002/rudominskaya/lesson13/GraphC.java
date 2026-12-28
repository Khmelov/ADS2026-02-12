package by.it.group551002.rudominskaya.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        Map<String, List<String>> adj = new TreeMap<>();
        Map<String, List<String>> revAdj = new TreeMap<>();
        Set<String> vertices = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) {
                continue;
            }
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            revAdj.computeIfAbsent(v, k -> new ArrayList<>()).add(u);
            vertices.add(u);
            vertices.add(v);
        }

        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>();

        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, order);
            }
        }

        visited.clear();
        while (!order.isEmpty()) {
            String v = order.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfs2(v, revAdj, visited, component);
                Collections.sort(component);
                System.out.println(String.join("", component));
            }
        }
    }

    private static void dfs1(String u, Map<String, List<String>> adj, Set<String> visited, Deque<String> order) {
        visited.add(u);
        List<String> neighbors = adj.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (!visited.contains(v)) {
                    dfs1(v, adj, visited, order);
                }
            }
        }
        order.push(u);
    }

    private static void dfs2(String u, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(u);
        component.add(u);
        List<String> neighbors = revAdj.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (!visited.contains(v)) {
                    dfs2(v, revAdj, visited, component);
                }
            }
        }
    }
}
