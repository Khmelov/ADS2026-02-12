package by.it.group510901.semenov.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        // ---------- 1. Парсинг входной строки ----------
        // Формат: "0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1"
        // Каждое ребро: "u -> v", рёбра разделены запятой с пробелом
        Set<String> vertices = new TreeSet<>();          // все вершины (лексикографически)
        Map<String, List<String>> adj = new HashMap<>(); // список смежности
        Map<String, Integer> indegree = new HashMap<>(); // входящая степень

        if (!line.isEmpty()) {
            String[] edges = line.split("\\s*,\\s*");
            for (String edge : edges) {
                String[] parts = edge.split("\\s*->\\s*");
                String from = parts[0].trim();
                String to   = parts[1].trim();

                vertices.add(from);
                vertices.add(to);

                adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                indegree.merge(to, 1, Integer::sum);
                indegree.putIfAbsent(from, 0);
            }
        }

        // ---------- 2. Алгоритм Кана с приоритетной очередью ----------
        // Компаратор: сравниваем вершины ЛЕКСИКОГРАФИЧЕСКИ (как строки),
        // а не как числа — иначе "10" < "2".
        PriorityQueue<String> pq = new PriorityQueue<>(
                Comparator.comparing(s -> s)   // естественный порядок строк
        );

        for (String v : vertices) {
            if (indegree.getOrDefault(v, 0) == 0) {
                pq.offer(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            String u = pq.poll();
            result.add(u);

            List<String> neighbors = adj.getOrDefault(u, Collections.emptyList());
            // сортируем соседей, чтобы при равнозначности порядок был стабильным
            Collections.sort(neighbors);
            for (String v : neighbors) {
                int deg = indegree.get(v) - 1;
                indegree.put(v, deg);
                if (deg == 0) {
                    pq.offer(v);
                }
            }
        }

        // ---------- 3. Проверка на цикл и вывод ----------
        if (result.size() != vertices.size()) {
            System.out.println("Граф содержит цикл — топологическая сортировка невозможна");
            return;
        }

        System.out.println(String.join(" ", result));
    }
}
