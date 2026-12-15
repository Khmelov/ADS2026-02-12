package by.it.group510902.yaskel.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        if (!line.isEmpty()) {
            for (String part : line.split(",")) {
                String[] edge = part.split("->");
                if (edge.length != 2) {
                    System.out.println("Ошибка формата: " + part.trim());
                    return;
                }
                String from = edge[0].trim();
                String to = edge[1].trim();

                adj.computeIfAbsent(from, k -> new HashSet<>());
                adj.computeIfAbsent(to, k -> new HashSet<>());
                inDegree.putIfAbsent(from, 0);
                inDegree.putIfAbsent(to, 0);

                // дубликаты рёбер не увеличивают степень повторно
                if (adj.get(from).add(to)) {
                    inDegree.merge(to, 1, Integer::sum);
                }
            }
        }

        // лексикографический порядок строк при равнозначных вершинах
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String v = queue.poll();
            result.add(v);
            for (String next : adj.get(v)) {
                int d = inDegree.merge(next, -1, Integer::sum);
                if (d == 0) {
                    queue.add(next);
                }
            }
        }

        // Если в результат попали не все вершины, значит, в графе есть цикл и сортировка невозможна.
        if (result.size() != adj.size()) {
            System.out.println("В графе есть цикл, топологическая сортировка невозможна");
            return;
        }

        System.out.println(String.join(" ", result));
    }
}