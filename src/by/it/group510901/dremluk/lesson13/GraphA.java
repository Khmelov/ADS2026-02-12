package by.it.group510901.dremluk.lesson13;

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

        // Граф в виде списка смежности
        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Integer> indegree = new HashMap<>();
        String[] edges = input.split("\\s*,\\s*");
        for (String edge : edges) {
            if (edge.isEmpty()) {
                continue;
            }

            // Разбиваем
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length != 2) {
                continue;
            }

            // Начальная и конечная вершины ребра
            String from = parts[0].trim();
            String to = parts[1].trim();

            // Если такой вершины ещё нет в графе — создаём её с пустым множеством соседей
            graph.computeIfAbsent(from, k -> new TreeSet<>());
            graph.computeIfAbsent(to, k -> new TreeSet<>());

            // Инициализируем входящую степень нулём
            indegree.putIfAbsent(from, 0);
            indegree.putIfAbsent(to, 0);

            if (graph.get(from).add(to)) {
                // новое
                indegree.put(to, indegree.get(to) + 1);
            }
        }
        PriorityQueue<String> queue = new PriorityQueue<>();

        // Ищем все вершины, в которые не входит ни одного ребра
        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) {
                // кладём их в очередь
                queue.add(entry.getKey());
            }
        }

        // Сюда будем собирать итоговый порядок обхода вершин
        List<String> result = new ArrayList<>();

        // Основной цикл алгоритма Кана
        while (!queue.isEmpty()) {
            // Достаём вершину с минимальным именем
            String current = queue.poll();
            result.add(current);

            // Перебираем всех соседей текущей вершины
            for (String next : graph.getOrDefault(current, Collections.emptySet())) {
                // «Удаляем» ребро
                indegree.put(next, indegree.get(next) - 1);
                // можно ставить его в очередь
                if (indegree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }

        // Если обработали не все вершины — значит, среди оставшихся есть цикл
        if (result.size() != indegree.size()) {
            System.out.println("Граф содержит цикл");
        } else {
            // Иначе печатаем порядок вершин через пробел
            System.out.println(String.join(" ", result));
        }
    }
}