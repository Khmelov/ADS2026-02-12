package by.it.group551004.fedoruk.lesson13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {

    public static void main(String[] args) {
        String line = new Scanner(System.in).nextLine();

        TreeMap<String, TreeSet<String>> graph = new TreeMap<>();
        Map<String, Set<String>> reversed = new TreeMap<>();
        for (String edge : line.split(",")) {
            String[] vertices = edge.split("->");
            String from = vertices[0].trim();
            String to = vertices[1].trim();
            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());
            reversed.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            reversed.computeIfAbsent(from, k -> new TreeSet<>());
        }

        List<String> finishOrder = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (String vertex : graph.descendingKeySet()) {
            fillFinishOrder(vertex, graph, visited, finishOrder);
        }
        Collections.reverse(finishOrder);

        StringBuilder result = new StringBuilder();
        visited.clear();
        for (String vertex : finishOrder) {
            if (!visited.contains(vertex)) {
                Set<String> component = new TreeSet<>();
                collectComponent(vertex, reversed, visited, component);
                result.append(String.join("", component)).append('\n');
            }
        }

        System.out.print(result);
    }

    private static void fillFinishOrder(String vertex, Map<String, TreeSet<String>> graph,
                                        Set<String> visited, List<String> finishOrder) {
        if (visited.add(vertex)) {
            for (String next : graph.get(vertex).descendingSet()) {
                fillFinishOrder(next, graph, visited, finishOrder);
            }
            finishOrder.add(vertex);
        }
    }

    private static void collectComponent(String vertex, Map<String, Set<String>> reversed,
                                         Set<String> visited, Set<String> component) {
        if (visited.add(vertex)) {
            component.add(vertex);
            for (String next : reversed.get(vertex)) {
                collectComponent(next, reversed, visited, component);
            }
        }
    }
}
