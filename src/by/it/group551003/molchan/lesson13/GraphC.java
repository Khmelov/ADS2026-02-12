package by.it.group551003.molchan.lesson13;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {

    private final Map<String, Set<String>> graph = new TreeMap<>();
    private final Map<String, Set<String>> reversed = new TreeMap<>();
    private final Set<String> visited = new HashSet<>();
    private final List<String> finishOrder = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        new GraphC().solve(scanner.nextLine());
    }

    private void solve(String line) {
        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();
            graph.computeIfAbsent(from, key -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, key -> new TreeSet<>());
            reversed.computeIfAbsent(to, key -> new TreeSet<>()).add(from);
            reversed.computeIfAbsent(from, key -> new TreeSet<>());
        }

        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                walkForward(vertex);
            }
        }

        visited.clear();
        for (int i = finishOrder.size() - 1; i >= 0; i--) {
            String vertex = finishOrder.get(i);
            if (!visited.contains(vertex)) {
                Set<String> component = new TreeSet<>();
                walkBack(vertex, component);
                System.out.println(String.join("", component));
            }
        }
    }

    private void walkForward(String vertex) {
        visited.add(vertex);
        for (String neighbor : graph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                walkForward(neighbor);
            }
        }
        finishOrder.add(vertex);
    }

    private void walkBack(String vertex, Set<String> component) {
        visited.add(vertex);
        component.add(vertex);
        for (String neighbor : reversed.get(vertex)) {
            if (!visited.contains(neighbor)) {
                walkBack(neighbor, component);
            }
        }
    }
}
