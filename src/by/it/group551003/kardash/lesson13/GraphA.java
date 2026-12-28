package by.it.group551003.kardash.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine(); // Пример: "0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1"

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

        // PriorityQueue обеспечивает лексикографический порядок (по алфавиту)
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) {
                queue.add(v);
            }
        }

        List<String> result = new ArrayList<>();

        // Алгоритм Кана (топологическая сортировка)
        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);

            List<String> neighbors = graph.getOrDefault(current, Collections.emptyList());
            for (String neighbor : neighbors) {
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);
                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Формирование и вывод результата
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(result.get(i));
        }
        System.out.println(sb.toString());
    }
}