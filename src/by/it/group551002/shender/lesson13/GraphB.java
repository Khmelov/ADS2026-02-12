package by.it.group551002.shender.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, List<String>> adj = new HashMap<>();
        Set<String> vertices = new HashSet<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            vertices.add(u);
            vertices.add(v);
        }

        Map<String, Integer> state = new HashMap<>();
        for (String v : vertices) {
            if (state.getOrDefault(v, 0) == 0) {
                if (hasCycle(v, adj, state)) {
                    System.out.println("yes");
                    return;
                }
            }
        }

        System.out.println("no");
    }

    private static boolean hasCycle(String u, Map<String, List<String>> adj, Map<String, Integer> state) {
        state.put(u, 1);
        List<String> neighbors = adj.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                int vState = state.getOrDefault(v, 0);
                if (vState == 1) return true;
                if (vState == 0 && hasCycle(v, adj, state)) return true;
            }
        }
        state.put(u, 2);
        return false;
    }
}