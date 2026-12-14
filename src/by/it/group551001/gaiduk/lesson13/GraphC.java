package by.it.group551001.gaiduk.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reverseGraph = new HashMap<>();
        Set<String> allVertices = new TreeSet<>(); // детерминированный обход

        if (!input.isEmpty()) {
            String[] edges = input.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                reverseGraph.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
            }
        }

        // Сортируем списки смежности один раз — детерминированный обход
        for (List<String> list : graph.values()) Collections.sort(list);
        for (List<String> list : reverseGraph.values()) Collections.sort(list);

        // 1. Первый проход DFS по исходному графу
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        for (String vertex : allVertices) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, stack);
            }
        }

        // 2. Второй проход DFS по транспонированному графу
        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!stack.isEmpty()) {
            String vertex = stack.pop();
            if (!visited.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfs2(vertex, reverseGraph, visited, component);
                Collections.sort(component);
                components.add(component);
            }
        }

        // 3. Вывод: Kosaraju даёт компоненты в топологическом порядке конденсации
        //    (истоки → стоки), поэтому выводим в прямом порядке.
        StringBuilder sb = new StringBuilder();
        for (List<String> comp : components) {
            for (String v : comp) {
                sb.append(v);
            }
            sb.append("\n");
        }
        System.out.print(sb.toString());

        scanner.close();
    }

    private static void dfs1(String vertex, Map<String, List<String>> graph,
                             Set<String> visited, Deque<String> stack) {
        visited.add(vertex);
        for (String neighbor : graph.getOrDefault(vertex, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, graph, visited, stack);
            }
        }
        stack.push(vertex);
    }

    private static void dfs2(String vertex, Map<String, List<String>> reverseGraph,
                             Set<String> visited, List<String> component) {
        visited.add(vertex);
        component.add(vertex);
        for (String neighbor : reverseGraph.getOrDefault(vertex, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, reverseGraph, visited, component);
            }
        }
    }
}