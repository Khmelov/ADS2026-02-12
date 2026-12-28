package by.it.group551003.kardash.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reverseGraph = new HashMap<>();
        Set<String> vertices = new HashSet<>();

        // Парсинг входной строки
        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();

            vertices.add(from);
            vertices.add(to);

            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            reverseGraph.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
        }

        for (String v : vertices) {
            graph.putIfAbsent(v, new ArrayList<>());
            reverseGraph.putIfAbsent(v, new ArrayList<>());
        }

        // Сортируем вершины для детерминированного порядка обхода
        List<String> sortedVertices = new ArrayList<>(vertices);
        Collections.sort(sortedVertices);

        // Алгоритм Косараю

        // Шаг 1: DFS по исходному графу, получаем порядок завершения вершин
        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();

        for (String v : sortedVertices) {
            if (!visited.contains(v)) {
                dfs1(v, graph, visited, order);
            }
        }

        // Шаг 2: DFS по транспонированному графу в обратном порядке завершения
        visited.clear();
        List<List<String>> sccs = new ArrayList<>();

        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (!visited.contains(v)) {
                List<String> scc = new ArrayList<>();
                dfs2(v, reverseGraph, visited, scc);
                Collections.sort(scc); // лексикографический порядок внутри компоненты
                sccs.add(scc);
            }
        }

        // SCC уже в правильном порядке (от истока к стоку), разворачивать НЕ нужно

        // Вывод: каждая компонента с новой строки, вершины слитно
        StringBuilder sb = new StringBuilder();
        for (List<String> scc : sccs) {
            for (String v : scc) {
                sb.append(v);
            }
            sb.append("\n");
        }
        System.out.print(sb.toString());
    }

    // DFS по исходному графу (записывает порядок завершения)
    private static void dfs1(String v, Map<String, List<String>> graph, Set<String> visited, List<String> order) {
        visited.add(v);
        List<String> neighbors = graph.get(v);
        Collections.sort(neighbors); // детерминированный порядок обхода
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, graph, visited, order);
            }
        }
        order.add(v);
    }

    // DFS по транспонированному графу (собирает вершины SCC)
    private static void dfs2(String v, Map<String, List<String>> reverseGraph, Set<String> visited, List<String> scc) {
        visited.add(v);
        scc.add(v);
        List<String> neighbors = reverseGraph.get(v);
        Collections.sort(neighbors); // детерминированный порядок обхода
        for (String neighbor : neighbors) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, reverseGraph, visited, scc);
            }
        }
    }
}