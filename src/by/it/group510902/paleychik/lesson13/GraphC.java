package by.it.group510902.paleychik.lesson13;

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

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, List<String>> revAdj = new HashMap<>();
        Set<String> vertices = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                vertices.add(from);
                vertices.add(to);

                adj.putIfAbsent(from, new ArrayList<>());
                adj.putIfAbsent(to, new ArrayList<>());
                adj.get(from).add(to);

                revAdj.putIfAbsent(from, new ArrayList<>());
                revAdj.putIfAbsent(to, new ArrayList<>());
                revAdj.get(to).add(from);
            }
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

    private static void dfs1(String current, Map<String, List<String>> adj, Set<String> visited, Deque<String> order) {
        visited.add(current);
        for (String next : adj.getOrDefault(current, Collections.emptyList())) {
            if (!visited.contains(next)) {
                dfs1(next, adj, visited, order);
            }
        }
        order.push(current);
    }

    private static void dfs2(String current, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(current);
        component.add(current);
        for (String next : revAdj.getOrDefault(current, Collections.emptyList())) {
            if (!visited.contains(next)) {
                dfs2(next, revAdj, visited, component);
            }
        }
    }
}