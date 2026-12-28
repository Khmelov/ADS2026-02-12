package by.it.group551001.biarezina.lesson13;

//Создайте класс GraphA в методе main которого считывается строка структуры орграфа вида:
//0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1
//
//Затем в консоль выводится его топологическая сортировка вида:
//0 1 2 3
//
//P.S. При равнозначности вершин их порядок вывода - лексикографический (т.е. по алфавиту)

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        // Списки смежности и степени входов
        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Set<String> allNodes = new HashSet<>();

        // Парсим входную строку вида: 0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            allNodes.add(u);
            allNodes.add(v);

            adj.putIfAbsent(u, new ArrayList<>());
            adj.get(u).add(v);
        }

        // Инициализируем степень входа (in-degree) для всех вершин равной 0
        for (String node : allNodes) {
            inDegree.put(node, 0);
        }

        // Вычисляем реальные входящие степени для каждой вершины
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            for (String neighbor : entry.getValue()) {
                inDegree.put(neighbor, inDegree.get(neighbor) + 1);
            }
        }

        // PriorityQueue гарантирует лексикографический порядок (по алфавиту)
        // для вершин с одинаковой доступностью (in-degree == 0)
        PriorityQueue<String> pq = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                pq.add(entry.getKey());
            }
        }

        List<String> topologicalOrder = new ArrayList<>();
        while (!pq.isEmpty()) {
            String u = pq.poll();
            topologicalOrder.add(u);

            if (adj.containsKey(u)) {
                for (String v : adj.get(u)) {
                    inDegree.put(v, inDegree.get(v) - 1);
                    if (inDegree.get(v) == 0) {
                        pq.add(v);
                    }
                }
            }
        }

        // Выводим результат через пробел
        System.out.println(String.join(" ", topologicalOrder));
    }
}