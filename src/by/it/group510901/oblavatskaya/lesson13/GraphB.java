package by.it.group510901.oblavatskaya.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine();

        Map<Integer, List<Integer>> adj = new HashMap<>();
        Set<Integer> vertices = new HashSet<>();

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length == 2) {
                int u = Integer.parseInt(parts[0].trim());
                int v = Integer.parseInt(parts[1].trim());
                vertices.add(u); vertices.add(v);
                adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v); // добавляю ребро u-v
            }
        }

        // цвет
        Map<Integer, Integer> color = new HashMap<>();
        for (int v : vertices) color.put(v, 0);   // все белые
        boolean hasCycle = false;
        for (int v : vertices) {
            if (color.get(v) == 0) { // из белой дфс
                if (dfs(v, adj, color)) {         // если нашёл цикл
                    hasCycle = true;
                    break;
                }
            }
        }

        System.out.println(hasCycle ? "yes" : "no");
    }

        private static boolean dfs(int u, Map<Integer, List<Integer>> adj, Map<Integer, Integer> color) {
        color.put(u, 1);                          // крашу в 1 — сейчас в стеке
        if (adj.containsKey(u)) {
            for (int v : adj.get(u)) {
                if (color.get(v) == 1) return true;   // серый сосед - цикл
                if (color.get(v) == 0 && dfs(v, adj, color)) return true; // идём в белую
            }
        }
        color.put(u, 2);                          // все соседи обработаны
        return false;                             // цикла нет
    }
}