package by.it.group551001.gaiduk.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();

        // Граф: вершина -> список смежных вершин
        Map<String, List<String>> graph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        // Парсинг строки
        if (!input.isEmpty()) {
            String[] edges = input.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.putIfAbsent(from, new ArrayList<>());
                graph.get(from).add(to);
            }
        }

        // Цвета вершин: 0 - белый (не посещена), 1 - серый (в процессе), 2 - черный (обработана)
        Map<String, Integer> color = new HashMap<>();
        for (String vertex : allVertices) {
            color.put(vertex, 0);
        }

        boolean hasCycle = false;

        // Запускаем DFS для каждой непосещенной вершины
        for (String vertex : allVertices) {
            if (color.get(vertex) == 0) {
                if (dfs(vertex, graph, color)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        // Вывод результата
        System.out.println(hasCycle ? "yes" : "no");

        scanner.close();
    }

    // Рекурсивный метод обхода в глубину
    private static boolean dfs(String vertex, Map<String, List<String>> graph, Map<String, Integer> color) {
        // Помечаем вершину как "в процессе" (серый)
        color.put(vertex, 1);

        List<String> neighbors = graph.getOrDefault(vertex, Collections.emptyList());
        for (String neighbor : neighbors) {
            // Если сосед серый — нашли цикл
            if (color.get(neighbor) == 1) {
                return true;
            }
            // Если сосед белый — идем вглубь
            if (color.get(neighbor) == 0) {
                if (dfs(neighbor, graph, color)) {
                    return true;
                }
            }
        }

        // Все потомки обработаны — помечаем как "черный"
        color.put(vertex, 2);
        return false;
    }
}