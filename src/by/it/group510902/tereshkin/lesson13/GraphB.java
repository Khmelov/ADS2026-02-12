package by.it.group510902.tereshkin.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        // Парсинг графа
        Map<String, Set<String>> graph = new TreeMap<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.trim().split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                graph.putIfAbsent(from, new TreeSet<>());
                graph.putIfAbsent(to, new TreeSet<>());
                graph.get(from).add(to);
            }
        }

        // Поиск цикла через DFS с цветами: 0 - белый, 1 - серый, 2 - чёрный
        Map<String, Integer> color = new HashMap<>();
        for (String node : graph.keySet()) {
            color.put(node, 0);
        }

        boolean hasCycle = false;
        for (String node : graph.keySet()) {
            if (color.get(node) == 0) {
                if (dfs(node, graph, color)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String node, Map<String, Set<String>> graph, Map<String, Integer> color) {
        color.put(node, 1); // серый — в процессе обработки
        for (String neighbor : graph.getOrDefault(node, Collections.emptySet())) {
            if (color.get(neighbor) == 1) {
                return true; // нашли обратное ребро — цикл
            }
            if (color.get(neighbor) == 0 && dfs(neighbor, graph, color)) {
                return true;
            }
        }
        color.put(node, 2); // чёрный — обработан
        return false;
    }
}