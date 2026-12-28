package by.it.group551002.pukalo.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) return;
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return;

        Map<String, Set<String>> graph = new TreeMap<>();

        // 1. Сначала просто собираем все уникальные ребра
        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            // Обязательно добавляем "to" как ключ, даже если у него нет исходящих ребер
            graph.putIfAbsent(to, new TreeSet<>());
        }

        // 2. Теперь считаем indegree на основе уже очищенных от дублей ребер
        Map<String, Integer> indegree = new TreeMap<>();
        for (String node : graph.keySet()) {
            indegree.put(node, 0);
        }
        for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
            for (String to : entry.getValue()) {
                indegree.put(to, indegree.get(to) + 1);
            }
        }

        // 3. Алгоритм Кана с приоритетной очередью
        PriorityQueue<String> pq = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : indegree.entrySet()) {
            if (e.getValue() == 0) pq.add(e.getKey());
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            String v = pq.poll();
            result.add(v);
            for (String to : graph.get(v)) {
                indegree.put(to, indegree.get(to) - 1);
                if (indegree.get(to) == 0) pq.add(to);
            }
        }

        System.out.println(String.join(" ", result));
    }
}