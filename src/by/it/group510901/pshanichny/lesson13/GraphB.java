package by.it.group510901.pshanichny.lesson13;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class GraphB {

    // Три состояния (цвета) вершин
    private static final int WHITE = 0; // Не посещена
    private static final int GRAY = 1;  // Сейчас в текущем пути обхода (в стеке рекурсии)
    private static final int BLACK = 2; // Полностью проверена, циклов из неё нет

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            System.out.println("no");
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        // Список смежности: вершина -> множество её соседей
        Map<String, Set<String>> graph = new HashMap<>();

        // 1. Парсинг строки вида "1 -> 2, 1 -> 3, 2 -> 3"
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new HashSet<>());
            graph.putIfAbsent(to, new HashSet<>());
            graph.get(from).add(to);
        }

        // 2. Изначально все вершины белые (не посещены)
        Map<String, Integer> color = new HashMap<>();
        for (String vertex : graph.keySet()) {
            color.put(vertex, WHITE);
        }

        // 3. Запускаем DFS из каждой белой вершины (на случай несвязного графа)
        boolean hasCycle = false;
        for (String vertex : graph.keySet()) {
            if (color.get(vertex) == WHITE) {
                if (dfs(vertex, graph, color)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String current, Map<String, Set<String>> graph, Map<String, Integer> color) {
        color.put(current, GRAY); // Вошли в вершину

        for (String neighbor : graph.get(current)) {
            int neighborColor = color.get(neighbor);
            if (neighborColor == GRAY) {
                return true; // Пришли в вершину, из которой ещё не вышли — найден цикл
            }
            if (neighborColor == WHITE) {
                if (dfs(neighbor, graph, color)) {
                    return true;
                }
            }
        }

        color.put(current, BLACK); // Проверили все ветки из вершины — выходим
        return false;
    }
}