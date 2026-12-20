package by.it.group551001.kondratiev.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String input = sc.nextLine();

        // Список смежности
        Map<Integer, List<Integer>> graph = new HashMap<>();

        // Степени входа вершин
        Map<Integer, Integer> inDegree = new HashMap<>();

        // Разбираем входную строку
        String[] edges = input.split(",");

        for (String edge : edges) {
            String[] vertices = edge.trim().split("->");

            int from = Integer.parseInt(vertices[0].trim());
            int to = Integer.parseInt(vertices[1].trim());

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);

            inDegree.putIfAbsent(from, 0);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }

        // Очередь с лексикографическим порядком
        PriorityQueue<Integer> queue = new PriorityQueue<>();

        // Добавляем вершины с нулевой входящей степенью
        for (int vertex : graph.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        List<Integer> result = new ArrayList<>();

        // Алгоритм Кана
        while (!queue.isEmpty()) {
            int vertex = queue.poll();
            result.add(vertex);

            for (int neighbor : graph.get(vertex)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);

                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Проверяем наличие цикла
        if (result.size() != graph.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}


