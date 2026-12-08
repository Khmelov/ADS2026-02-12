package by.it.group510901.krot.lesson13;


import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String input = scanner.nextLine();

        // Список смежности графа
        Map<String, List<String>> graph = new HashMap<>();

        // Входящие степени вершин
        Map<String, Integer> inDegree = new HashMap<>();

        // Разделяем строку на отдельные рёбра
        String[] edges = input.split(",");

        for (String edge : edges) {
            String[] vertices = edge.split("->");

            String from = vertices[0].trim();
            String to = vertices[1].trim();

            // Добавляем вершины в граф
            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            // Добавляем ребро
            graph.get(from).add(to);

            // Инициализируем входящие степени
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);

            // Увеличиваем входящую степень
            inDegree.put(to, inDegree.get(to) + 1);
        }

        // Очередь с лексикографическим приоритетом
        PriorityQueue<String> queue = new PriorityQueue<>();

        // Добавляем вершины с входящей степенью 0
        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        List<String> result = new ArrayList<>();

        // Алгоритм Кана
        while (!queue.isEmpty()) {
            String vertex = queue.poll();

            result.add(vertex);

            for (String neighbor : graph.get(vertex)) {
                inDegree.put(neighbor,
                        inDegree.get(neighbor) - 1);

                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Вывод результата
        System.out.println(String.join(" ", result));
    }
}
