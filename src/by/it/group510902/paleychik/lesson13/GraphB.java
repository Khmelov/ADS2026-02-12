package by.it.group510902.paleychik.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, List<String>> adjList = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] vertices = edge.split("->");
            if (vertices.length == 2) {
                String from = vertices[0].trim();
                String to = vertices[1].trim();

                adjList.putIfAbsent(from, new ArrayList<>());
                adjList.putIfAbsent(to, new ArrayList<>());
                adjList.get(from).add(to);

                allVertices.add(from);
                allVertices.add(to);
            }
        }

        Map<String, Integer> state = new HashMap<>();
        boolean hasCycle = false;

        for (String vertex : allVertices) {
            if (state.getOrDefault(vertex, 0) == 0) {
                if (dfsHasCycle(vertex, adjList, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfsHasCycle(String current, Map<String, List<String>> adjList, Map<String, Integer> state) {
        state.put(current, 1);

        for (String neighbor : adjList.getOrDefault(current, Collections.emptyList())) {
            int neighborState = state.getOrDefault(neighbor, 0);
            if (neighborState == 1) {
                return true;
            }
            if (neighborState == 0 && dfsHasCycle(neighbor, adjList, state)) {
                return true;
            }
        }

        state.put(current, 2);
        return false;
    }
}