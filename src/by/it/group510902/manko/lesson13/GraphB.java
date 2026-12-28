package by.it.group510902.manko.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";
        if (line.isEmpty()) { System.out.println("no"); return; }

        Map<String, List<String>> adj = new HashMap<>();
        for (String part : line.split(",")) {
            String[] ab = part.split("->");
            String a = ab[0].trim(), b = ab[1].trim();
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
            adj.computeIfAbsent(b, k -> new ArrayList<>());
        }

        // 0 - белый, 1 - серый (в стеке), 2 - чёрный (обработан)
        Map<String, Integer> color = new HashMap<>();
        for (String v : adj.keySet()) color.put(v, 0);

        boolean hasCycle = false;
        for (String v : adj.keySet()) {
            if (color.get(v) == 0 && dfs(v, adj, color)) { hasCycle = true; break; }
        }
        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String u, Map<String, List<String>> adj, Map<String, Integer> color) {
        color.put(u, 1);
        for (String v : adj.get(u)) {
            int c = color.get(v);
            if (c == 1) return true;            // ребро в серую вершину — цикл
            if (c == 0 && dfs(v, adj, color)) return true;
        }
        color.put(u, 2);
        return false;
    }
}