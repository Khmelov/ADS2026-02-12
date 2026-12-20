package by.it.group551001.bolbas.lesson13;

import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Считываем всю строку целиком
        String line = scanner.nextLine().trim();

        // Граф: ключ — вершина, значение — список смежных вершин (куда идут рёбра)
        Map<Integer, List<Integer>> graph = new TreeMap<>();
        // Входящие степени вершин
        Map<Integer, Integer> inDegree = new TreeMap<>();

        // Парсим строку вида "1 -> 2, 1 -> 3, 2 -> 3"
        if (!line.isEmpty()) {
            String[] edges = line.split(",");

            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                int from = Integer.parseInt(parts[0].trim());
                int to = Integer.parseInt(parts[1].trim());

                // Добавляем вершины в граф (если их ещё нет)
                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                inDegree.putIfAbsent(from, 0);
                inDegree.putIfAbsent(to, 0);

                // Добавляем ребро
                graph.get(from).add(to);

                // Увеличиваем входящую степень
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        // Алгоритм Кана: если обработали все вершины — цикла нет
        Queue<Integer> queue = new LinkedList<>();

        // Добавляем все вершины с входящей степенью 0
        for (Map.Entry<Integer, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        int processed = 0;

        while (!queue.isEmpty()) {
            int vertex = queue.poll();
            processed++;

            // Уменьшаем входящие степени соседей
            List<Integer> neighbors = graph.getOrDefault(vertex, Collections.emptyList());
            for (int neighbor : neighbors) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Если обработали не все вершины — есть цикл
        if (processed != inDegree.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}