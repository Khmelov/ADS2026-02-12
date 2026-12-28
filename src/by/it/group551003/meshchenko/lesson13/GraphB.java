package by.it.group551003.meshchenko.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";

        Map<String, Set<String>> adj = new TreeMap<>();
        Set<String> allVertices = new TreeSet<>();

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] edge = part.split("->");
            if (edge.length < 2) continue;
            String from = edge[0].trim();
            String to = edge[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;

            adj.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            allVertices.add(from);
            allVertices.add(to);
        }

        Map<String, Integer> color = new HashMap<>();
        for (String v : allVertices) color.put(v, 0);

        boolean hasCycle = false;
        for (String v : allVertices) {
            if (color.get(v) == 0 && dfs(v, adj, color)) {
                hasCycle = true;
                break;
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String u, Map<String, Set<String>> adj, Map<String, Integer> color) {
        color.put(u, 1);
        for (String v : adj.getOrDefault(u, Collections.emptySet())) {
            int c = color.get(v);
            if (c == 1) return true;
            if (c == 0 && dfs(v, adj, color)) return true;
        }
        color.put(u, 2);
        return false;
    }
}