package by.it.group551001.kotsuba.lesson13;

import java.util.*;

public class GraphB {

    private static final int WHITE = 0;
    private static final int GRAY = 1;
    private static final int BLACK = 2;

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

        Map<String, List<String>> graph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            }
        }

        Map<String, Integer> state = new HashMap<>();
        for (String v : allVertices) {
            state.put(v, WHITE);
        }

        boolean hasCycle = false;
        for (String v : allVertices) {
            if (state.get(v) == WHITE) {
                if (dfs(v, graph, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }
        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String u, Map<String, List<String>> graph, Map<String, Integer> state) {
        state.put(u, GRAY);

        List<String> neighbors = graph.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (state.get(v) == GRAY) {
                    return true;
                }

                if (state.get(v) == WHITE) {
                    if (dfs(v, graph, state)) {
                        return true;
                    }
                }
            }
        }

        state.put(u, BLACK);
        return false;
    }
}