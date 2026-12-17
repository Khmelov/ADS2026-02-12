package by.it.group510902.petrenko.lesson13;
import java.util.*;
public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        // Подготовка структур для хранения графа
        Map<Integer, List<Integer>> graph = new HashMap<>();
        Set<Integer> allVertices = new TreeSet<>();
        // Парсинг входной строки и построение графа
        String[] edges = input.split(",");
        for (String edge : edges) {
            edge = edge.trim();
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                int from = Integer.parseInt(parts[0].trim());
                int to = Integer.parseInt(parts[1].trim());
                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                allVertices.add(from);
                allVertices.add(to);
            }
        }
        // Запуск проверки на циклы
        boolean hasCycle = false;
        // 0 - белый (не посещен), 1 - серый (в процессе), 2 - черный (завершен)
        Map<Integer, Integer> color = new HashMap<>();
        for (int vertex : allVertices) {
            color.put(vertex, 0);
        }
        for (int vertex : allVertices) {
            if (color.get(vertex) == 0) {
                if (dfs(vertex, graph, color)) {
                    hasCycle = true;
                    break;
                }
            }
        }
        // Вывод результата
        if (hasCycle) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
        scanner.close();
    }
    private static boolean dfs(int vertex, Map<Integer, List<Integer>> graph, Map<Integer, Integer> color) {
        // Красим текущую вершину в серый цвет
        color.put(vertex, 1);
        List<Integer> neighbors = graph.get(vertex);
        if (neighbors != null) {
            for (int neighbor : neighbors) {
                // Если сосед серый, значит нашли цикл
                if (color.get(neighbor) == 1) {
                    return true;
                }
                // Если сосед белый — идем в него рекурсивно
                if (color.get(neighbor) == 0) {
                    if (dfs(neighbor, graph, color)) {
                        return true;
                    }
                }
            }
        }
        // Прошли всех соседей, красим в черный
        color.put(vertex, 2);
        return false;
    }
}