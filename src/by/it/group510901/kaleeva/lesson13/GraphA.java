package by.it.group510901.kaleeva.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        // Считываем строку с описанием графа из консоли.
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        // Создаём список смежности для хранения графа типа откуда куда идут ребра и колво входящих ребер
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // Разбираем входную строку по запятым и стрелкам "->", заполняя граф и считая входящие рёбра.
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);

            graph.get(from).add(to);
            inDegree.put(to, inDegree.get(to) + 1);
        }

        // Кладём в очередь с приоритетом все вершины, в которые не входит ни одно ребро (очередь сама держит алфавитный порядок).
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        // Алгоритм Кана: достаём самую раннюю по алфавиту свободную вершину, пишем в ответ и "убираем" её исходящие рёбра.
        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);

            for (String neighbor : graph.get(current)) {
                int newDegree = inDegree.get(neighbor) - 1;
                inDegree.put(neighbor, newDegree);
                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Выводим отсортированные вершины через пробел.
        System.out.println(String.join(" ", result));
    }
}