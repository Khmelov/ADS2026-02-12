package by.it.group510902.yantsukevich.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        Map<Integer, List<Integer>> graph = new HashMap<>();

        for (String edge : input.split(", ")) {
            String[] vertices = edge.split(" -> ");

            int from = Integer.parseInt(vertices[0]);
            int to = Integer.parseInt(vertices[1]);

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
        }

        Map<Integer, Integer> state = new HashMap<>();

        for (int vertex : graph.keySet()) {
            if (state.getOrDefault(vertex, 0) == 0) {
                if (dfs(vertex, graph, state)) {
                    System.out.println("yes");
                    return;
                }
            }
        }

        System.out.println("no");
    }

    static boolean dfs(int vertex,
                       Map<Integer, List<Integer>> graph,
                       Map<Integer, Integer> state) {

        state.put(vertex, 1);

        for (int neighbor : graph.get(vertex)) {
            int neighborState = state.getOrDefault(neighbor, 0);

            if (neighborState == 1) {
                return true;
            }

            if (neighborState == 0) {
                if (dfs(neighbor, graph, state)) {
                    return true;
                }
            }
        }

        state.put(vertex, 2);
        return false;
    }
}
