package by.it.group510901.gulchenko.lesson13;

import java.util.*;

public class GraphC {

    private static void fillOrder(
            String vertex,
            Map<String, Set<String>> graph,
            Set<String> visited,
            Deque<String> order
    ) {
        if (!visited.add(vertex)) {
            return;
        }

        for (String next : graph.get(vertex)) {
            fillOrder(next, graph, visited, order);
        }

        order.push(vertex);
    }

    private static void collectComponent(
            String vertex,
            Map<String, Set<String>> reversedGraph,
            Set<String> visited,
            Set<String> component
    ) {
        if (!visited.add(vertex)) {
            return;
        }

        component.add(vertex);

        for (String next : reversedGraph.get(vertex)) {
            collectComponent(next, reversedGraph, visited, component);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            return;
        }

        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Set<String>> reversedGraph = new TreeMap<>();

        for (String edge : input.split(",")) {
            String[] vertices = edge.split("->");
            String from = vertices[0].trim();
            String to = vertices[1].trim();

            graph.putIfAbsent(from, new TreeSet<>());
            graph.putIfAbsent(to, new TreeSet<>());

            reversedGraph.putIfAbsent(from, new TreeSet<>());
            reversedGraph.putIfAbsent(to, new TreeSet<>());

            graph.get(from).add(to);
            reversedGraph.get(to).add(from);
        }

        // Первый проход: порядок завершения обхода исходного графа.
        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>();

        for (String vertex : graph.keySet()) {
            fillOrder(vertex, graph, visited, order);
        }

        // Второй проход: компоненты в обратном графе от истоков к стокам.
        visited.clear();
        StringBuilder output = new StringBuilder();

        while (!order.isEmpty()) {
            String vertex = order.pop();

            if (visited.contains(vertex)) {
                continue;
            }

            Set<String> component = new TreeSet<>();
            collectComponent(vertex, reversedGraph, visited, component);

            for (String member : component) {
                output.append(member);
            }

            output.append('\n');
        }

        System.out.print(output);
    }
}