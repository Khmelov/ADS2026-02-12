package by.it.group551003.sologub.lesson13;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        scanner.close();

        if (input.isEmpty()) {
            return;
        }

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Set<String>> revAdj = new HashMap<>();
        TreeSet<String> vertices = new TreeSet<>();

        for (String rawEdge : input.split(",")) {
            String edge = rawEdge.trim();
            if (edge.isEmpty()) {
                continue;
            }
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();

            vertices.add(from);
            vertices.add(to);
            adj.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            adj.computeIfAbsent(to, k -> new TreeSet<>());
            revAdj.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            revAdj.computeIfAbsent(from, k -> new TreeSet<>());
        }

        Set<String> visited = new HashSet<>();
        Deque<String> orderStack = new ArrayDeque<>();

        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfsFirst(v, adj, visited, orderStack);
            }
        }

        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!orderStack.isEmpty()) {
            String v = orderStack.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfsSecond(v, revAdj, visited, component);
                component.sort(Comparator.naturalOrder());
                components.add(component);
            }
        }

        for (List<String> component : components) {
            System.out.println(String.join("", component));
        }
    }

    private static void dfsFirst(
            String current,
            Map<String, Set<String>> adj,
            Set<String> visited,
            Deque<String> orderStack
    ) {
        visited.add(current);
        for (String next : adj.getOrDefault(current, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfsFirst(next, adj, visited, orderStack);
            }
        }
        orderStack.push(current);
    }

    private static void dfsSecond(String current, Map<String, Set<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(current);
        component.add(current);
        for (String next : revAdj.getOrDefault(current, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfsSecond(next, revAdj, visited, component);
            }
        }
    }
}