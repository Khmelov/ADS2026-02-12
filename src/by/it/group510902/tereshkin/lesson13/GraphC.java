package by.it.group510902.tereshkin.lesson13;

import java.util.*;

public class GraphC {

    static Map<String, Set<String>> graph = new TreeMap<>();
    static Map<String, Set<String>> reverseGraph = new TreeMap<>();
    static Set<String> visited = new HashSet<>();
    static List<String> order = new ArrayList<>();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        graph.clear();
        reverseGraph.clear();
        visited.clear();
        order.clear();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");

            for (String edge : edges) {
                String[] parts = edge.trim().split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                graph.putIfAbsent(from, new TreeSet<>());
                graph.putIfAbsent(to, new TreeSet<>());

                reverseGraph.putIfAbsent(from, new TreeSet<>());
                reverseGraph.putIfAbsent(to, new TreeSet<>());

                graph.get(from).add(to);
                reverseGraph.get(to).add(from);
            }
        }

        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex);
            }
        }

        visited.clear();

        List<String> result = new ArrayList<>();

        Collections.reverse(order);

        for (String vertex : order) {
            if (!visited.contains(vertex)) {
                Set<String> component = new TreeSet<>();
                dfs2(vertex, component);
                result.add(String.join("", component));
            }
        }

        for (String component : result) {
            System.out.println(component);
        }
    }

    static void dfs1(String vertex) {
        visited.add(vertex);

        for (String neighbor : graph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor);
            }
        }

        order.add(vertex);
    }

    static void dfs2(String vertex, Set<String> component) {
        visited.add(vertex);
        component.add(vertex);

        for (String neighbor : reverseGraph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, component);
            }
        }
    }
}