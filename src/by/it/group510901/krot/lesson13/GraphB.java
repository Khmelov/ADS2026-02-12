package by.it.group510901.krot.lesson13;


import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        // Список смежности
        Map<String, List<String>> graph = new HashMap<>();

        // Входящие степени вершин
        Map<String, Integer> inDegree = new HashMap<>();

        // Разбиваем строку на рёбра
        String[] edges = input.split(",");

        for (String edge : edges) {
            String[] vertices = edge.split("->");

            String from = vertices[0].trim();
            String to = vertices[1].trim();

            // Добавляем вершины
            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            // Добавляем ребро
            graph.get(from).add(to);

            // Инициализируем входящие степени
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);

            inDegree.put(to, inDegree.get(to) + 1);
        }

        // Очередь вершин
        Queue<String> queue = new ArrayDeque<>();

        // Добавляем вершины с входящей степенью 0
        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        // Количество обработанных вершин
        int count = 0;

        // Алгоритм Кана
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            count++;

            for (String neighbor : graph.get(vertex)) {
                inDegree.put(neighbor,
                        inDegree.get(neighbor) - 1);

                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Проверяем наличие цикла
        if (count < graph.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}

