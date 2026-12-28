package by.it.group510902.kozak.lesson13;


import java.util.*;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String input = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        // Разбираем рёбра
        String[] edges = input.split(", ");

        for (String edge : edges) {
            String[] vertices = edge.split(" -> ");

            String from = vertices[0];
            String to = vertices[1];

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);

            inDegree.putIfAbsent(from, 0);
            inDegree.put(to, inDegree.getOrDefault(to, 0) + 1);
        }

        // Добавляем вершины с нулевой степенью входа
        Queue<String> queue = new LinkedList<>();

        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                queue.add(vertex);
            }
        }

        int count = 0;

        // Удаляем вершины
        while (!queue.isEmpty()) {
            String vertex = queue.poll();

            count++;

            for (String neighbor : graph.get(vertex)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);

                if (inDegree.get(neighbor) == 0) {
                    queue.add(neighbor);
                }
            }
        }

        // Проверяем наличие цикла
        if (count == inDegree.size()) {
            System.out.println("no");
        } else {
            System.out.println("yes");
        }
    }
}

