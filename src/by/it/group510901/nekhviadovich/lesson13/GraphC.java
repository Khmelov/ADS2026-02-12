package by.it.group510901.nekhviadovich.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        // Обычный граф и инвертированный (транспонированный) граф
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> revGraph = new HashMap<>();
        Set<String> allVertices = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();

                allVertices.add(u);
                allVertices.add(v);

                graph.putIfAbsent(u, new ArrayList<>());
                graph.putIfAbsent(v, new ArrayList<>());
                revGraph.putIfAbsent(u, new ArrayList<>());
                revGraph.putIfAbsent(v, new ArrayList<>());

                graph.get(u).add(v);
                revGraph.get(v).add(u); // Инвертируем направление ребра
            }
        }

        // 1-й проход DFS: записываем вершины в порядке времени выхода (в стек)
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();

        for (String v : allVertices) {
            if (!visited.contains(v)) {
                dfs1(v, graph, visited, stack);
            }
        }

        // 2-й проход DFS по инвертированному графу в порядке извлечения из стека
        visited.clear();
        while (!stack.isEmpty()) {
            String v = stack.pop();
            if (!visited.contains(v)) {
                // TreeSet автоматически сортирует вершины внутри компоненты по алфавиту
                Set<String> component = new TreeSet<>();
                dfs2(v, revGraph, visited, component);

                // Выводим вершины текущей компоненты слитно, без пробелов
                System.out.println(String.join("", component));
            }
        }
    }

    private static void dfs1(String u, Map<String, List<String>> graph, Set<String> visited, Deque<String> stack) {
        visited.add(u);
        for (String v : graph.get(u)) {
            if (!visited.contains(v)) {
                dfs1(v, graph, visited, stack);
            }
        }
        stack.push(u);
    }

    private static void dfs2(String u, Map<String, List<String>> revGraph, Set<String> visited, Set<String> component) {
        visited.add(u);
        component.add(u);
        for (String v : revGraph.get(u)) {
            if (!visited.contains(v)) {
                dfs2(v, revGraph, visited, component);
            }
        }
    }
}
