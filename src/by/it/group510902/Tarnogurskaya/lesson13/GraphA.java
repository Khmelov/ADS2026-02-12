package by.it.group510902.Tarnogurskaya.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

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
            String from = parts[0].trim();
            String to = parts[1].trim();
            // если вершин еще нет в нашем графе, создаем для них пустые множества соседей
            graph.computeIfAbsent(from, k -> new TreeSet<>());
            graph.computeIfAbsent(to, k -> new TreeSet<>());
            indegree.putIfAbsent(from, 0);
            indegree.putIfAbsent(to, 0);
            // добавляем ребро в граф
            if (graph.get(from).add(to)) {
                indegree.put(to, indegree.get(to) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        // ищем стартовые вершины, входящая степень равна 0
        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }
        List<String> result = new ArrayList<>();
        // алгоритм кана
        while (!queue.isEmpty()) {
            // достаем из очереди самую раннюю свободную вершину в ответ
            String current = queue.poll();
            result.add(current);
            // смотрим на соседей
            for (String next : graph.getOrDefault(current, Collections.emptySet())) {
                indegree.put(next, indegree.get(next) - 1);

                if (indegree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }

        if (result.size() != indegree.size()) {
            System.out.println("Граф содержит цикл");
        } else {
            System.out.println(String.join(" ", result));
        }
    }
}