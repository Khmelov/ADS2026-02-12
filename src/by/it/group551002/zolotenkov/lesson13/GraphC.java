package by.it.group551002.zolotenkov.lesson13;

import java.util.*;


public class GraphC {

    private static final Map<String, TreeSet<String>> graph = new TreeMap<>();
    private static final Map<String, TreeSet<String>> reversed = new TreeMap<>();
    private static final Set<String> visited = new HashSet<>();
    private static final List<String> order = new ArrayList<>();

    public static void main(String[] args) {
        graph.clear();
        reversed.clear();
        visited.clear();
        order.clear();
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine() : "";

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            String from = parts[0].trim();
            String to = parts[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;
            addVertex(from);
            addVertex(to);
            graph.get(from).add(to);
            reversed.get(to).add(from);
        }

        for (String v : graph.keySet()) {
            if (!visited.contains(v)) dfs1(v);
        }

        visited.clear();
        StringBuilder out = new StringBuilder();
        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (visited.contains(v)) continue;
            TreeSet<String> component = new TreeSet<>();

            dfs2(v, component);
            for (String x : component) out.append(x);
            out.append('\n');
        }
        System.out.print(out);
    }

    private static void addVertex(String v) {
        graph.computeIfAbsent(v, k -> new TreeSet<>());
        reversed.computeIfAbsent(v, k -> new TreeSet<>());
    }

    private static void dfs1(String v) {
        visited.add(v);
        for (String u : graph.get(v)) {
            if (!visited.contains(u)) dfs1(u);
        }
        order.add(v);
    }

    private static void dfs2(String v, Set<String> component) {
        visited.add(v);
        component.add(v);
        for (String u : reversed.get(v)) {
            if (!visited.contains(u)) dfs2(u, component);
        }
    }
}