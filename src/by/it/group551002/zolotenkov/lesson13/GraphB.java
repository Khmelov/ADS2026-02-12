package by.it.group551002.zolotenkov.lesson13;

import java.util.*;


public class GraphB {

    private static final Map<String, List<String>> adj = new TreeMap<>();
    private static final Map<String, Integer> color = new HashMap<>();

    public static void main(String[] args) {
        adj.clear();
        color.clear();
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine() : "";

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            String from = parts[0].trim();
            String to = parts[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            adj.computeIfAbsent(to, k -> new ArrayList<>());
        }

        boolean hasCycle = false;
        for (String v : adj.keySet()) {
            if (!color.containsKey(v) && dfs(v)) {
                hasCycle = true;
                break;
            }
        }
        System.out.println(hasCycle ? "yes" : "no");
    }


    private static boolean dfs(String v) {
        color.put(v, 1);
        for (String u : adj.get(v)) {
            Integer c = color.get(u);
            if (c == null) {
                if (dfs(u)) return true;
            } else if (c == 1) {
                return true;
            }
        }
        color.put(v, 2);
        return false;
    }
}