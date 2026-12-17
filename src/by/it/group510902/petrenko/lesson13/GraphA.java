package by.it.group510902.petrenko.lesson13;
import java.util.*;
public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        // Подготовка структур для хранения графа
        Map<String, List<String>> graph = new HashMap<>();
        Set<String> allVertices = new TreeSet<>();
        // Парсинг входной строки и построение графа
        String[] edges = input.split(",");
        for (String edge : edges) {
            edge = edge.trim();
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();
                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                allVertices.add(from);
                allVertices.add(to);
            }
        }
        List<String> result = topologicalSort(graph, allVertices);
        // Вывод результата через пробел
        for (int i = 0; i < result.size(); i++) {
            if (i > 0) System.out.print(" ");
            System.out.print(result.get(i));
        }
        System.out.println();
        scanner.close();
    }
    private static List<String> topologicalSort(Map<String, List<String>> graph, Set<String> allVertices) {
        // Подсчет входящих степеней для каждой вершины
        Map<String, Integer> inDegree = new HashMap<>();
        for (String vertex : allVertices) {
            inDegree.put(vertex, 0);
        }
        for (List<String> neighbors : graph.values()) {
            for (String neighbor : neighbors) {
                inDegree.put(neighbor, inDegree.get(neighbor) + 1);
            }
        }
        // PriorityQueue сортирует элементы в лексикографическом порядке
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String vertex : allVertices) {
            if (inDegree.get(vertex) == 0) {
                queue.offer(vertex);
            }
        }
        // Топологическая сортировка
        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);
            List<String> neighbors = graph.get(current);
            if (neighbors != null) {
                for (String neighbor : neighbors) {
                    inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                    if (inDegree.get(neighbor) == 0) {
                        queue.offer(neighbor);
                    }
                }
            }
        }
        return result;
    }
}