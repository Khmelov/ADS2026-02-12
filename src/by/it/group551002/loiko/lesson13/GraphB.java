package by.it.group551002.loiko.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        // Список смежности для графа
        Map<String, List<String>> adj = new HashMap<>();
        // Множество всех вершин (чтобы обойти даже те, у которых нет входящих стрелок)
        Set<String> allNodes = new HashSet<>();

        String[] edges = input.split(", ");
        for (String edge : edges) {
            String[] parts = edge.split(" -> ");
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.putIfAbsent(u, new ArrayList<>());
            adj.get(u).add(v);

            allNodes.add(u);
            allNodes.add(v);
        }

        // Состояния вершин: 0 - белый (не посещен), 1 - серый (в процессе), 2 - черный (завершен)
        Map<String, Integer> color = new HashMap<>();
        for (String node : allNodes) {
            color.put(node, 0);
        }

        boolean hasCycle = false;

        // Запускаем DFS из каждой непосещенной вершины
        for (String node : allNodes) {
            if (color.get(node) == 0) {
                if (dfs(node, adj, color)) {
                    hasCycle = true;
                    break; // Нашли цикл — дальше можно не искать
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    // Рекурсивный DFS
    private static boolean dfs(String u, Map<String, List<String>> adj, Map<String, Integer> color) {
        // Красим вершину в серый цвет (зашли в неё)
        color.put(u, 1);

        // Проходим по всем соседям
        List<String> neighbors = adj.getOrDefault(u, Collections.emptyList());
        for (String v : neighbors) {
            int vColor = color.get(v);
            if (vColor == 1) {
                // Нашли серую вершину — это цикл!
                return true;
            }
            if (vColor == 0) {
                // Если сосед белый — идем вглубь
                if (dfs(v, adj, color)) {
                    return true;
                }
            }
        }

        // Все соседи обработаны, цикла через эту вершину нет. Красим в черный.
        color.put(u, 2);
        return false;
    }
}