package by.it.group551001.romanov.lesson13;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;

/**
 * Задание A: топологическая сортировка орграфа.
 * Вход:  "0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1"
 * Выход: "0 1 2 3"
 * При равнозначности вершин выводится лексикографически наименьшая.
 */
public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine() : "";
        System.out.println(topologicalSort(input));
    }

    /**
     * Алгоритм Кана: берём вершины с нулевой полустепенью захода,
     * выводим их и уменьшаем полустепени соседей.
     * Очередь готовых вершин — PriorityQueue, поэтому порядок лексикографический.
     */
    public static String topologicalSort(String input) {
        Map<String, Set<String>> next = new HashMap<>();   // вершина -> её соседи
        Map<String, Integer> inDegree = new HashMap<>();   // вершина -> полустепень захода

        for (String edge : input.split(",")) {
            String[] ends = edge.split("->");
            if (ends.length != 2) continue;
            String from = ends[0].trim();
            String to = ends[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;

            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);
            next.computeIfAbsent(from, k -> new HashSet<>());
            // повторное ребро не должно увеличивать полустепень второй раз
            if (next.get(from).add(to)) {
                inDegree.merge(to, 1, Integer::sum);
            }
        }

        PriorityQueue<String> ready = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) ready.add(e.getKey());
        }

        StringBuilder result = new StringBuilder();
        while (!ready.isEmpty()) {
            String v = ready.poll();
            if (result.length() > 0) result.append(' ');
            result.append(v);

            for (String u : next.getOrDefault(v, Collections.<String>emptySet())) {
                if (inDegree.merge(u, -1, Integer::sum) == 0) {
                    ready.add(u);
                }
            }
        }
        return result.toString();
    }
}
