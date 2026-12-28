package by.it.group551001.anenko.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            System.out.println("no");
            return;
        }

        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, List<String>> graph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                graph.get(from).add(to);

                allVertices.add(from);
                allVertices.add(to);
            }
        }

        Map<String, Integer> visited = new HashMap<>();
        boolean hasCycle = false;

        for (String vertex : allVertices) {
            if (visited.getOrDefault(vertex, 0) == 0) {
                if (dfsHasCycle(vertex, graph, visited)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfsHasCycle(String current, Map<String, List<String>> graph, Map<String, Integer> visited) {

        visited.put(current, 1);

        List<String> neighbors = graph.get(current);
        if (neighbors != null) {
            for (String neighbor : neighbors) {
                int state = visited.getOrDefault(neighbor, 0);

                if (state == 1) {
                    return true;
                }

                if (state == 0 && dfsHasCycle(neighbor, graph, visited)) {
                    return true;
                }
            }
        }

        visited.put(current, 2);
        return false;
    }
}