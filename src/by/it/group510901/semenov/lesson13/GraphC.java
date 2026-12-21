package by.it.group510901.semenov.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        // ---------- 1. Парсинг ----------
        Set<String> vertices = new TreeSet<>();
        Map<String, List<String>> adj     = new HashMap<>(); // прямой граф
        Map<String, List<String>> radj    = new HashMap<>(); // обратный граф

        if (!line.isEmpty()) {
            String[] edges = line.split("\\s*,\\s*");
            for (String edge : edges) {
                String[] parts = edge.split("\\s*->\\s*");
                String from = parts[0].trim();
                String to   = parts[1].trim();

                vertices.add(from);
                vertices.add(to);

                adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                radj.computeIfAbsent(to,  k -> new ArrayList<>()).add(from);
                adj.putIfAbsent(to,  new ArrayList<>());
                radj.putIfAbsent(from, new ArrayList<>());
            }
        }

        // ---------- 2. Первый проход DFS по прямому графу ----------
        // Собираем порядок выхода (post-order) — вершины в порядке завершения.
        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>(); // стек: кладём в момент выхода

        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, order);
            }
        }

        // ---------- 3. Второй проход DFS по обратному графу ----------
        // Идём в порядке, обратном порядку выхода из первого DFS.
        // Каждое дерево обхода = одна SCC.
        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!order.isEmpty()) {
            String v = order.pop();
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfs2(v, radj, visited, comp);
                Collections.sort(comp); // лексикографический порядок внутри
                components.add(comp);
            }
        }

        // ---------- 4. Вывод ----------
        // Косараю при таком порядке обхода даёт компоненты в топологическом
        // порядке: исток → сток. Это ровно то, что требуется.
        StringBuilder sb = new StringBuilder();
        for (List<String> comp : components) {
            for (String v : comp) {
                sb.append(v);
            }
            sb.append('\n');
        }
        System.out.print(sb);
    }

    // DFS по прямому графу — заполняет order в порядке post-order
    private static void dfs1(String v,
                             Map<String, List<String>> graph,
                             Set<String> visited,
                             Deque<String> order) {
        visited.add(v);
        for (String neighbor : graph.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, graph, visited, order);
            }
        }
        order.push(v); // выходим — кладём в стек
    }

    // DFS по обратному графу — собирает один компонент
    private static void dfs2(String v,
                             Map<String, List<String>> graph,
                             Set<String> visited,
                             List<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String neighbor : graph.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, graph, visited, comp);
            }
        }
    }
}
