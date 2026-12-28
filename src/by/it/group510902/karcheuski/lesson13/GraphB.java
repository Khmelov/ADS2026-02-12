package by.it.group510902.karcheuski.lesson13;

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

        Set<Integer> allVertices = new TreeSet<>();
        Map<Integer, List<Integer>> adj = new HashMap<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;

            int from = Integer.parseInt(parts[0].trim());
            int to = Integer.parseInt(parts[1].trim());

            allVertices.add(from);
            allVertices.add(to);
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
        }

        boolean hasCycle = false;

        for (Integer startVertex : allVertices) {
            if (dfsHasCycle(startVertex, adj, new HashSet<>(), new HashSet<>())) {
                hasCycle = true;
                break;
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfsHasCycle(int v, Map<Integer, List<Integer>> adj, Set<Integer> visited, Set<Integer> currentPath) {
        if (currentPath.contains(v)) {
            return true;
        }
        if (visited.contains(v)) {
            return false;
        }

        visited.add(v);
        currentPath.add(v);

        List<Integer> neighbors = adj.get(v);
        if (neighbors != null) {
            for (int neighbor : neighbors) {
                if (dfsHasCycle(neighbor, adj, visited, currentPath)) {
                    return true;
                }
            }
        }

        currentPath.remove(v);
        return false;
    }
}