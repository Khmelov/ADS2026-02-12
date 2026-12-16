package by.it.group551001.bolbas.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        // Граф: ключ — вершина (строка), значение — список смежных
        Map<String, List<String>> graph = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();
        Set<String> allVertices = new TreeSet<>();

        // Парсим строку вида "0 -> 1" или "A -> B, A -> C, ..."
        if (!line.isEmpty()) {
            String[] edges = line.split(",");

            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);

                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                inDegree.putIfAbsent(from, 0);
                inDegree.putIfAbsent(to, 0);

                graph.get(from).add(to);
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        // Убеждаемся, что все вершины есть в inDegree
        for (String v : allVertices) {
            graph.putIfAbsent(v, new ArrayList<>());
            inDegree.putIfAbsent(v, 0);
        }

        // Топологическая сортировка (алгоритм Кана)
        // PriorityQueue для лексикографического порядка
        PriorityQueue<String> queue = new PriorityQueue<>();

        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> sorted = new ArrayList<>();

        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            sorted.add(vertex);

            for (String neighbor : graph.getOrDefault(vertex, Collections.emptyList())) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Проверка на цикл
        if (sorted.size() != allVertices.size()) {
            System.out.println("Граф содержит цикл — топологическая сортировка невозможна");
        } else {
            // Вывод через пробел
            System.out.println(String.join(" ", sorted));
        }
    }
}