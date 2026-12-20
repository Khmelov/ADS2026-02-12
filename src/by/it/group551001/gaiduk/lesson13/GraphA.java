package by.it.group551001.gaiduk.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Считываем всю строку целиком
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();

        // Граф: вершина -> список смежных вершин
        Map<String, List<String>> graph = new HashMap<>();
        // Входящие степени вершин (in-degree)
        Map<String, Integer> inDegree = new HashMap<>();
        // Множество всех вершин (чтобы учесть изолированные)
        Set<String> allVertices = new HashSet<>();

        // Парсинг строки
        if (!input.isEmpty()) {
            String[] edges = input.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;

                String from = parts[0].trim();
                String to = parts[1].trim();

                // Добавляем вершины в общий список
                allVertices.add(from);
                allVertices.add(to);

                // Инициализируем структуры для вершин, если их еще нет
                graph.putIfAbsent(from, new ArrayList<>());
                inDegree.putIfAbsent(from, 0);
                inDegree.putIfAbsent(to, 0);

                // Добавляем ребро
                graph.get(from).add(to);
                // Увеличиваем входящую степень
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        // Приоритетная очередь для лексикографического порядка
        PriorityQueue<String> queue = new PriorityQueue<>();

        // Добавляем вершины без входящих ребер (степень 0)
        for (String vertex : allVertices) {
            if (inDegree.getOrDefault(vertex, 0) == 0) {
                queue.add(vertex);
            }
        }

        List<String> result = new ArrayList<>();

        // Алгоритм Кана
        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);

            // Обрабатываем соседей
            List<String> neighbors = graph.getOrDefault(current, Collections.emptyList());
            for (String neighbor : neighbors) {
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);

                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Вывод результата
        // Проверка на цикл (если вершин в результате меньше, чем всего вершин — граф циклический)
        if (result.size() < allVertices.size()) {
            System.out.println("Граф содержит цикл, топологическая сортировка невозможна.");
        } else {
            System.out.println(String.join(" ", result));
        }

        scanner.close();
    }
}