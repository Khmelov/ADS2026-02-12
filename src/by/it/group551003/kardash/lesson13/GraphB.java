package by.it.group551003.kardash.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine(); // Пример: "1 -> 2, 1 -> 3, 2 -> 3"

        // Структуры данных для графа
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Set<String> vertices = new HashSet<>();

        // Парсинг входной строки
        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();

            vertices.add(from);
            vertices.add(to);

            graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }

        // Инициализация inDegree = 0 для вершин без входящих ребер
        for (String v : vertices) {
            inDegree.putIfAbsent(v, 0);
        }

        // Очередь для вершин с inDegree == 0
        Queue<String> queue = new LinkedList<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) {
                queue.add(v);
            }
        }

        int processedCount = 0;

        // Алгоритм Кана (топологическая сортировка)
        while (!queue.isEmpty()) {
            String current = queue.poll();
            processedCount++;

            List<String> neighbors = graph.getOrDefault(current, Collections.emptyList());
            for (String neighbor : neighbors) {
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);
                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Если обработаны не все вершины - есть цикл
        if (processedCount < vertices.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}