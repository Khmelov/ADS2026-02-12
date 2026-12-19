package by.it.group510902.omelkovich.lesson13;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, List<String>> edges = new TreeMap<>();
        Map<String, List<String>> reversed = new TreeMap<>();

        for (String part : line.split(",")) {
            String[] ab = part.split("->");
            String from = ab[0].trim();
            String to = ab[1].trim();
            edges.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            edges.computeIfAbsent(to, k -> new ArrayList<>());
            reversed.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
            reversed.computeIfAbsent(from, k -> new ArrayList<>());
        }

        Set<String> visited = new TreeSet<>();
        List<String> finishOrder = new ArrayList<>();
        for (String v : edges.keySet()) {
            if (!visited.contains(v)) {
                dfsOrder(v, edges, visited, finishOrder);
            }
        }

        visited.clear();
        for (int i = finishOrder.size() - 1; i >= 0; i--) {
            String v = finishOrder.get(i);
            if (!visited.contains(v)) {
                Set<String> component = new TreeSet<>();
                dfsCollect(v, reversed, visited, component);
                StringBuilder sb = new StringBuilder();
                for (String s : component) sb.append(s);
                System.out.println(sb);
            }
        }
    }

    private static void dfsOrder(String v, Map<String, List<String>> g, Set<String> visited, List<String> order) {
        visited.add(v);
        for (String next : g.get(v)) {
            if (!visited.contains(next)) dfsOrder(next, g, visited, order);
        }
        order.add(v);
    }

    private static void dfsCollect(String v, Map<String, List<String>> g, Set<String> visited, Set<String> component) {
        visited.add(v);
        component.add(v);
        for (String next : g.get(v)) {
            if (!visited.contains(next)) dfsCollect(next, g, visited, component);
        }
    }
}
