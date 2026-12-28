package by.it.group510901.pshanichny.lesson13;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        // Обычный граф G и транспонированный граф G^T (все рёбра развёрнуты)
        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Set<String>> reversedGraph = new TreeMap<>();

        // 1. Парсинг строки вида "C->B, C->I, I->A, ..."
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new TreeSet<>());
            graph.putIfAbsent(to, new TreeSet<>());
            reversedGraph.putIfAbsent(from, new TreeSet<>());
            reversedGraph.putIfAbsent(to, new TreeSet<>());

            graph.get(from).add(to);
            reversedGraph.get(to).add(from); // Для G^T записываем обратное ребро
        }

        // 2. Первый проход DFS по исходному графу G: заполняем стек по времени выхода
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();

        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfsOrder(vertex, graph, visited, stack);
            }
        }

        // 3. Второй проход DFS по транспонированному графу G^T в порядке извлечения из стека
        visited.clear();
        while (!stack.isEmpty()) {
            String vertex = stack.pop();
            if (!visited.contains(vertex)) {
                // TreeSet автоматически держит вершины внутри компоненты по алфавиту
                Set<String> component = new TreeSet<>();
                dfsCollect(vertex, reversedGraph, visited, component);
                System.out.println(String.join("", component));
            }
        }
    }

    // Первый DFS: кладёт вершину в стек после обхода всех её потомков
    private static void dfsOrder(String current, Map<String, Set<String>> graph,
                                 Set<String> visited, Deque<String> stack) {
        visited.add(current);
        for (String neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsOrder(neighbor, graph, visited, stack);
            }
        }
        stack.push(current);
    }

    // Второй DFS: собирает все вершины одной компоненты сильной связности
    private static void dfsCollect(String current, Map<String, Set<String>> reversedGraph,
                                   Set<String> visited, Set<String> component) {
        visited.add(current);
        component.add(current);
        for (String neighbor : reversedGraph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsCollect(neighbor, reversedGraph, visited, component);
            }
        }
    }
}