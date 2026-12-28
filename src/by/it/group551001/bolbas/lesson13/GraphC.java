package by.it.group551001.bolbas.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Считываем всю строку целиком
        String line = scanner.nextLine().trim();

        // Граф: ключ — вершина, значение — список смежных (куда идут рёбра)
        // Используем TreeMap для лексикографического порядка вершин
        Map<String, List<String>> graph = new TreeMap<>();
        // Обратный граф: ключ — вершина, значение — список входящих рёбер
        Map<String, List<String>> reverseGraph = new TreeMap<>();

        // Все вершины (для случая изолированных)
        Set<String> allVertices = new TreeSet<>();

        // Парсим строку вида "C->B, C->I, I->A, ..."
        if (!line.isEmpty()) {
            String[] edges = line.split(",");

            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                reverseGraph.putIfAbsent(from, new ArrayList<>());
                reverseGraph.putIfAbsent(to, new ArrayList<>());

                graph.get(from).add(to);
                reverseGraph.get(to).add(from);
            }
        }

        // Убеждаемся, что все вершины есть в обоих графах
        for (String v : allVertices) {
            graph.putIfAbsent(v, new ArrayList<>());
            reverseGraph.putIfAbsent(v, new ArrayList<>());
        }

        // ==================== Алгоритм Косараю ====================
        // Шаг 1: DFS по исходному графу, записываем порядок завершения
        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>();

        // Обходим вершины в лексикографическом порядке
        for (String v : allVertices) {
            if (!visited.contains(v)) {
                dfs1(v, graph, visited, order);
            }
        }

        // Шаг 2: DFS по обратному графу в порядке убывания времени завершения
        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!order.isEmpty()) {
            String v = order.pop(); // берём с конца (наибольшее время завершения)
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfs2(v, reverseGraph, visited, component);
                Collections.sort(component); // лексикографический порядок внутри компоненты
                components.add(component);
            }
        }

        // ==================== Упорядочивание компонент ====================
        // Строим граф между компонентами (конденсация)
        // Нумеруем компоненты
        Map<String, Integer> vertexToComponent = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            for (String v : components.get(i)) {
                vertexToComponent.put(v, i);
            }
        }

        int n = components.size();
        // Рёбра между компонентами
        Set<Integer>[] compGraph = new Set[n];
        for (int i = 0; i < n; i++) compGraph[i] = new TreeSet<>();

        for (String from : graph.keySet()) {
            for (String to : graph.get(from)) {
                int cFrom = vertexToComponent.get(from);
                int cTo = vertexToComponent.get(to);
                if (cFrom != cTo) {
                    compGraph[cFrom].add(cTo);
                }
            }
        }

        // Топологическая сортировка компонент (алгоритм Кана)
        // Исток — компонента с нулевой входящей степенью
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) {
            for (int j : compGraph[i]) {
                inDegree[j]++;
            }
        }

        // PriorityQueue для лексикографического порядка компонент
        // Ключ сортировки — первая (минимальная) вершина компоненты
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) ->
                components.get(a).get(0).compareTo(components.get(b).get(0))
        );

        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) pq.add(i);
        }

        List<Integer> topoOrder = new ArrayList<>();
        while (!pq.isEmpty()) {
            int c = pq.poll();
            topoOrder.add(c);
            for (int next : compGraph[c]) {
                if (--inDegree[next] == 0) {
                    pq.add(next);
                }
            }
        }

        // ==================== Вывод ====================
        StringBuilder sb = new StringBuilder();
        for (int c : topoOrder) {
            for (String v : components.get(c)) {
                sb.append(v);
            }
            sb.append("\n");
        }

        // Убираем последний перевод строки
        if (sb.length() > 0) sb.setLength(sb.length() - 1);
        System.out.println(sb);
    }

    // DFS для первого прохода: записываем порядок завершения
    private static void dfs1(String v, Map<String, List<String>> graph,
                             Set<String> visited, Deque<String> order) {
        visited.add(v);
        for (String u : graph.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(u)) {
                dfs1(u, graph, visited, order);
            }
        }
        order.push(v); // добавляем в стек после обработки всех соседей
    }

    // DFS для второго прохода: собираем компоненту
    private static void dfs2(String v, Map<String, List<String>> graph,
                             Set<String> visited, List<String> component) {
        visited.add(v);
        component.add(v);
        for (String u : graph.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(u)) {
                dfs2(u, graph, visited, component);
            }
        }
    }
}
