package by.it.group510901.kostykovich.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] nodes = edge.trim().split("->");
            if (nodes.length < 2) {
                continue;
            }
            String from = nodes[0].trim();
            String to = nodes[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            graph.get(from).add(to);
        }

        Map<String, Integer> state = new HashMap<>();

        boolean hasCycle = false;
        for (String node : graph.keySet()) {
            if (state.getOrDefault(node, 0) == 0) {
                if (dfsHasCycle(node, graph, state)) {
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfsHasCycle(String current, Map<String, List<String>> graph, Map<String, Integer> state) {
        state.put(current, 1);

        for (String neighbor : graph.get(current)) {
            int neighborState = state.getOrDefault(neighbor, 0);

            if (neighborState == 1) {
                return true;
            }
            if (neighborState == 0) {
                if (dfsHasCycle(neighbor, graph, state)) {
                    return true;
                }
            }
        }

        state.put(current, 2);
        return false;
    }
}
