package by.it.group551002.pukalo.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";

        Map<String, List<String>> graph = new TreeMap<>();
        Map<String, List<String>> reversed = new TreeMap<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                graph.putIfAbsent(to, new ArrayList<>());

                reversed.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
                reversed.putIfAbsent(from, new ArrayList<>());
            }
        }

        // 1) Первый обход — запоминаем порядок завершения
        Set<String> visited = new HashSet<>();
        Stack<String> finishOrder = new Stack<>();
        for (String v : graph.keySet()) {
            if (!visited.contains(v)) dfs1(v, graph, visited, finishOrder);
        }

        // 2) Второй обход по обратному графу в обратном порядке завершения
        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!finishOrder.isEmpty()) {
            String v = finishOrder.pop();
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfs2(v, reversed, visited, comp);
                Collections.sort(comp);
                components.add(comp);
            }
        }

        // Вывод: каждая компонента — строка, узлы склеены
        for (List<String> comp : components) {
            System.out.println(String.join("", comp));
        }
    }

    private static void dfs1(String v, Map<String, List<String>> graph,
                             Set<String> visited, Stack<String> order) {
        visited.add(v);
        for (String to : graph.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(to)) dfs1(to, graph, visited, order);
        }
        order.push(v);
    }

    private static void dfs2(String v, Map<String, List<String>> reversed,
                             Set<String> visited, List<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String to : reversed.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(to)) dfs2(to, reversed, visited, comp);
        }
    }
}