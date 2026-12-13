package by.it.group551001.kuzminich.lesson13;

import java.util.*;

/**
 * Проверка орграфа на наличие циклов.
 * Вход:  1 -> 2, 1 -> 3, 2 -> 3
 * Выход: no
 *
 * Идея: если удалось «снять» все вершины алгоритмом Кана (топологическая
 * сортировка), цикла нет. Если часть вершин осталась, они лежат на цикле
 * или достижимы из него.
 */
public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Integer> indeg = new HashMap<>();

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] ft = part.split("->");
            String from = ft[0].trim();
            String to = ft[1].trim();

            adj.computeIfAbsent(from, k -> new HashSet<>());
            adj.computeIfAbsent(to, k -> new HashSet<>());
            indeg.putIfAbsent(from, 0);
            indeg.putIfAbsent(to, 0);

            if (adj.get(from).add(to)) {
                indeg.merge(to, 1, Integer::sum);
            }
        }

        Deque<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> e : indeg.entrySet()) {
            if (e.getValue() == 0) queue.add(e.getKey());
        }

        int processed = 0;
        while (!queue.isEmpty()) {
            String v = queue.poll();
            processed++;
            for (String w : adj.get(v)) {
                if (indeg.merge(w, -1, Integer::sum) == 0) {
                    queue.add(w);
                }
            }
        }

        // петля вида "1 -> 1" тоже даст processed < размера графа
        System.out.println(processed < adj.size() ? "yes" : "no");
    }
}