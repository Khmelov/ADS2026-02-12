package by.it.group510901.nekhviadovich.lesson13;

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

        // Список смежности для хранения графа и карта входящих степеней вершин
        Map<String, List<String>> adjList = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // Разбиваем входную строку на отдельные ребра
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();

                // Инициализируем вершины в картах
                adjList.putIfAbsent(u, new ArrayList<>());
                adjList.putIfAbsent(v, new ArrayList<>());
                inDegree.putIfAbsent(u, 0);
                inDegree.putIfAbsent(v, 0);

                // Добавляем ребро u -> v и увеличиваем входящую степень v
                adjList.get(u).add(v);
                inDegree.put(v, inDegree.get(v) + 1);
            }
        }

        // Очередь для вершин с нулевой входящей степенью
        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        int visitedCount = 0;
        while (!queue.isEmpty()) {
            String current = queue.poll();
            visitedCount++;

            for (String neighbor : adjList.get(current)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Если посетили не все вершины, значит в графе есть цикл
        if (visitedCount < inDegree.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}
