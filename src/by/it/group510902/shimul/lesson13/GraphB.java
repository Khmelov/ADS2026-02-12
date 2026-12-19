package by.it.group510902.shimul.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine();

        // Парсинг графа
        Map<String, List<String>> graph = new HashMap<>();
        Set<String> nodes = new HashSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();
                graph.putIfAbsent(u, new ArrayList<>());
                graph.get(u).add(v);
                nodes.add(u);
                nodes.add(v);
            }
        }

        // Проверка на циклы с помощью DFS
        // state: 0 - не посещена, 1 - в процессе обхода (в стеке рекурсии), 2 - полностью обработана
        Map<String, Integer> state = new HashMap<>();
        for (String node : nodes) {
            state.put(node, 0);
        }

        boolean hasCycle = false;
        for (String node : nodes) {
            if (state.get(node) == 0) {
                if (hasCycleDFS(node, graph, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        if (hasCycle) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }

    private static boolean hasCycleDFS(String u, Map<String, List<String>> graph, Map<String, Integer> state) {
        state.put(u, 1);
        List<String> neighbors = graph.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                int vState = state.getOrDefault(v, 0);
                if (vState == 1) {
                    return true;
                }
                if (vState == 0) {
                    if (hasCycleDFS(v, graph, state)) {
                        return true;
                    }
                }
            }
        }
        state.put(u, 2); // Помечаем как полностью обработанную
        return false;
    }
}