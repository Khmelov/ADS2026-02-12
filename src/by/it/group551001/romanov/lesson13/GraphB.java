package by.it.group551001.romanov.lesson13;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/**
 * Задание B: есть ли в орграфе цикл.
 * Вход:  "1 -> 2, 1 -> 3, 2 -> 3"  -> выход: "no"
 * Вход:  "0 -> 1, 1 -> 2, 2 -> 0"  -> выход: "yes"
 */
public class GraphB {

    private static final int WHITE = 0;   // вершину ещё не посещали
    private static final int GRAY = 1;    // вершина в текущем пути DFS
    private static final int BLACK = 2;   // все потомки вершины обработаны

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        System.out.println(hasCycle(input) ? "yes" : "no");
    }

    /**
     * DFS с тремя цветами. Ребро в серую вершину означает, что мы вернулись
     * по текущему пути DFS к его вершине, то есть нашли цикл.
     */
    public static boolean hasCycle(String input) {
        Map<String, Set<String>> next = new HashMap<>();   // вершина -> её соседи

        for (String edge : input.split(",")) {
            String[] ends = edge.split("->");
            if (ends.length != 2) continue;
            String from = ends[0].trim();
            String to = ends[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;

            next.computeIfAbsent(from, k -> new HashSet<>()).add(to);
            next.computeIfAbsent(to, k -> new HashSet<>());   // сток тоже вершина графа
        }

        Map<String, Integer> color = new HashMap<>();
        for (String v : next.keySet()) {
            if (color.getOrDefault(v, WHITE) == WHITE && dfs(v, next, color)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Обход в глубину из вершины v.
     * @return true, если из v достижим цикл
     */
    private static boolean dfs(String v, Map<String, Set<String>> next, Map<String, Integer> color) {
        color.put(v, GRAY);
        for (String u : next.get(v)) {
            int c = color.getOrDefault(u, WHITE);
            if (c == GRAY) {
                return true;                       // вернулись в вершину текущего пути
            }
            if (c == WHITE && dfs(u, next, color)) {
                return true;
            }
            // чёрная вершина: её ветка уже проверена, пропускаем
        }
        color.put(v, BLACK);
        return false;
    }
}
