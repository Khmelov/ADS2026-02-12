package by.it.group551002.pukalo.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";

        Map<String, List<String>> graph = new TreeMap<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();
                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                graph.putIfAbsent(to, new ArrayList<>());
            }
        }

        Map<String, Integer> color = new HashMap<>(); // 0 - белый, 1 - серый, 2 - чёрный
        for (String v : graph.keySet()) color.put(v, 0);

        boolean hasCycle = false;
        for (String v : graph.keySet()) {
            if (color.get(v) == 0 && dfs(v, graph, color)) {
                hasCycle = true;
                break;
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String v, Map<String, List<String>> graph, Map<String, Integer> color) {
        color.put(v, 1); // серый
        for (String to : graph.getOrDefault(v, Collections.emptyList())) {
            if (color.get(to) == 1) return true; // обратное ребро → цикл
            if (color.get(to) == 0 && dfs(to, graph, color)) return true;
        }
        color.put(v, 2); // чёрный
        return false;
    }
}