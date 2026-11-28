package by.it.group551002.mazin.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        // Прямой граф и обратный граф
        Map<String, List<String>> adj = new TreeMap<>();
        Map<String, List<String>> revAdj = new TreeMap<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();

                adj.putIfAbsent(u, new ArrayList<>());
                adj.putIfAbsent(v, new ArrayList<>());
                revAdj.putIfAbsent(u, new ArrayList<>());
                revAdj.putIfAbsent(v, new ArrayList<>());

                adj.get(u).add(v);
                revAdj.get(v).add(u); // Инвертируем ребро
            }
        }

        // Сортируем списки соседей для детерминированного обхода
        for (List<String> neighbors : adj.values()) {
            Collections.sort(neighbors);
        }
        for (List<String> neighbors : revAdj.values()) {
            Collections.sort(neighbors);
        }

        // Первый DFS по прямому графу для заполнения стека по времени выхода
        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>();

        for (String node : adj.keySet()) {
            if (!visited.contains(node)) {
                dfs1(node, adj, visited, order);
            }
        }

        // Второй DFS по инвертированному графу в порядке убывания времени выхода
        visited.clear();
        while (!order.isEmpty()) {
            String node = order.pop();
            if (!visited.contains(node)) {
                List<String> component = new ArrayList<>();
                dfs2(node, revAdj, visited, component);

                // Сортируем вершины внутри компоненты лексикографически
                Collections.sort(component);
                // Выводим без пробелов и табуляции
                System.out.println(String.join("", component));
            }
        }
    }

    private static void dfs1(String u, Map<String, List<String>> adj, Set<String> visited, Deque<String> order) {
        visited.add(u);
        for (String v : adj.get(u)) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, order);
            }
        }
        order.push(u);
    }

    private static void dfs2(String u, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(u);
        component.add(u);
        for (String v : revAdj.get(u)) {
            if (!visited.contains(v)) {
                dfs2(v, revAdj, visited, component);
            }
        }
    }
}

