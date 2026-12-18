package by.it.group510902.zenkovich.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();

        Map<String, Set<String>> graph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);
                graph.computeIfAbsent(from, k -> new HashSet<>()).add(to);
            }
        }

        Map<String, Integer> color = new HashMap<>();
        for (String v : allVertices) {
            color.put(v, 0);
        }

        boolean hasCycle = false;
        for (String v : allVertices) {
            if (color.get(v) == 0) {
                if (dfs(v, graph, color)) {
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

    private static boolean dfs(String node, Map<String, Set<String>> graph, Map<String, Integer> color) {
        color.put(node, 1);

        for (String neighbor : graph.getOrDefault(node, Collections.emptySet())) {
            if (color.get(neighbor) == 1) {
                return true;
            }
            if (color.get(neighbor) == 0) {
                if (dfs(neighbor, graph, color)) {
                    return true;
                }
            }
        }

        color.put(node, 2);
        return false;
    }
}
