package by.it.group551001.anenko.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }

        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return;
        }

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reversedGraph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                graph.get(from).add(to);

                reversedGraph.putIfAbsent(from, new ArrayList<>());
                reversedGraph.putIfAbsent(to, new ArrayList<>());
                reversedGraph.get(to).add(from);

                allVertices.add(from);
                allVertices.add(to);
            }
        }

        List<String> order = new ArrayList<>();
        Set<String> visited = new HashSet<>();

        List<String> sortedVertices = new ArrayList<>(allVertices);
        Collections.sort(sortedVertices);

        for (String vertex : sortedVertices) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, order);
            }
        }

        Set<String> visited2 = new HashSet<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            String vertex = order.get(i);
            if (!visited2.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfs2(vertex, reversedGraph, visited2, component);

                Collections.sort(component);

                StringBuilder sb = new StringBuilder();
                for (String v : component) {
                    sb.append(v);
                }
                System.out.println(sb.toString());
            }
        }
    }

    private static void dfs1(String v, Map<String, List<String>> graph, Set<String> visited, List<String> order) {
        visited.add(v);
        List<String> neighbors = graph.get(v);
        if (neighbors != null) {
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    dfs1(neighbor, graph, visited, order);
                }
            }
        }
        order.add(v);
    }

    private static void dfs2(String v, Map<String, List<String>> reversedGraph, Set<String> visited, List<String> component) {
        visited.add(v);
        component.add(v);
        List<String> neighbors = reversedGraph.get(v);
        if (neighbors != null) {
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    dfs2(neighbor, reversedGraph, visited, component);
                }
            }
        }
    }
}