package by.it.group510901.dremluk.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        // Граф в виде списка смежности
        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();
        String[] edges = input.split("\\s*,\\s*");
        for (String edge : edges) {
            if (edge.isEmpty()) {
                continue;
            }
            String[] parts = edge.split("\\s*->\\s*");

            if (parts.length != 2) {
                continue;
            }

            // Начальная и конечная вершины ребра
            String from = parts[0].trim();
            String to = parts[1].trim();

            // Если такой вершины ещё нет — создаём её с пустым множеством соседей
            graph.computeIfAbsent(from, k -> new TreeSet<>());
            graph.computeIfAbsent(to, k -> new TreeSet<>());

            // Инициализируем входящую степень нулём
            indegree.putIfAbsent(from, 0);
            indegree.putIfAbsent(to, 0);

            //  новое
            if (graph.get(from).add(to)) {
                indegree.put(to, indegree.get(to) + 1);
            }
        }
        // нам нужно только узнать, есть цикл или нет
        Deque<String> queue = new ArrayDeque<>();

        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        // Счётчик обработанных вершин — по нему в конце поймём, есть ли цикл
        int processed = 0;

        while (!queue.isEmpty()) {
            // Достаём вершину из очереди
            String current = queue.poll();
            // Считаем её обработанной
            processed++;

            // Перебираем всех соседей текущей вершины
            for (String next : graph.getOrDefault(current, Collections.emptySet())) {
                // «Удаляем» ребро уменьшаем входящую степень
                indegree.put(next, indegree.get(next) - 1);
                // Если входящая степень стала 0 — все предки next обработаны,
                // можно ставить его в очередь
                if (indegree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }
        // иначе часть вершин «застряла» из-за цикла ("yes")
        System.out.println(processed == indegree.size() ? "no" : "yes");
    }
}