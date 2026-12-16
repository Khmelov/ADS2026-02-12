package by.it.group510902.petrenko.lesson13;
import java.util.*;
public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        // Подготовка структур для хранения графа
        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reverseGraph = new HashMap<>();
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
                reverseGraph.computeIfAbsent(to, k -> new ArrayList<>()).add(from); // Обратный граф
                allVertices.add(from);
                allVertices.add(to);
            }
        }
        // Шаг 1: Обход в глубину для запоминания порядка завершения
        Set<String> visited = new HashSet<>();
        Stack<String> finishOrder = new Stack<>();
        for (String vertex : allVertices) {
            if (!visited.contains(vertex)) {
                dfsOrder(vertex, graph, visited, finishOrder);
            }
        }
        // Шаг 2 и 3: Обход обратного графа в порядке завершения
        Set<String> visitedReverse = new HashSet<>();
        List<List<String>> components = new ArrayList<>();
        while (!finishOrder.isEmpty()) {
            String vertex = finishOrder.pop();
            if (!visitedReverse.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfsComponent(vertex, reverseGraph, visitedReverse, component);
                Collections.sort(component); // Сортируем вершины в компоненте по алфавиту
                components.add(component);
            }
        }
        // Шаг 4: Вывод компонент
        for (List<String> component : components) {
            for (String v : component) {
                System.out.print(v);
            }
            System.out.println();
        }
        scanner.close();
    }
    // Обычный DFS для заполнения стека порядком завершения
    private static void dfsOrder(String vertex, Map<String, List<String>> graph, Set<String> visited, Stack<String> finishOrder) {
        visited.add(vertex);
        List<String> neighbors = graph.get(vertex);
        if (neighbors != null) {
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    dfsOrder(neighbor, graph, visited, finishOrder);
                }
            }
        }
        finishOrder.push(vertex); // Добавляем в стек, когда все соседи обработаны
    }
    // DFS для сбора вершин одной компоненты
    private static void dfsComponent(String vertex, Map<String, List<String>> reverseGraph, Set<String> visited, List<String> component) {
        visited.add(vertex);
        component.add(vertex);
        List<String> neighbors = reverseGraph.get(vertex);
        if (neighbors != null) {
            for (String neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    dfsComponent(neighbor, reverseGraph, visited, component);
                }
            }
        }
    }
}