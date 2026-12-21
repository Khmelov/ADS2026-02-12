package by.it.group510901.filimonova.lesson01.lesson13;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.TreeSet;

// Компоненты сильной связности (алгоритм Косарайю).
// Ввод:  C->B, C->I, I->A, A->D, D->I, D->B, B->H, H->D, D->E, H->E, E->G, A->F, G->F, F->K, K->G
// Вывод:
// C
// ABDHI
// E
// FGK
public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = "";
        if (scanner.hasNextLine()) {
            line = scanner.nextLine();
        }
        TreeMap<String, TreeSet<String>> graph = readGraph(line);
        TreeMap<String, TreeSet<String>> reversed = reverseGraph(graph);

        // Шаг 1: обход в глубину исходного графа, запоминаем порядок ВЫХОДА из вершин
        TreeSet<String> visited = new TreeSet<>();
        ArrayList<String> order = new ArrayList<>();
        for (String v : graph.keySet()) { // вершины перебираем по алфавиту
            if (!visited.contains(v)) {
                dfsOrder(v, graph, visited, order);
            }
        }

        // обход в глубину обратного графа, вершины берём с конца списка order
        // вершина, из которой вышли последней, лежит в компоненте-истоке
        visited.clear();
        StringBuilder result = new StringBuilder();
        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (!visited.contains(v)) {
                TreeSet<String> component = new TreeSet<>(); // TreeSet сам отсортирует вершины
                dfsCollect(v, reversed, visited, component);
                for (String c : component) {
                    result.append(c); // вершины компоненты пишем подряд без пробелов
                }
                result.append("\n");
            }
        }
        System.out.print(result);
    }

    // Превращает строку "A->B, B->C" в список смежности
    static TreeMap<String, TreeSet<String>> readGraph(String line) {
        TreeMap<String, TreeSet<String>> graph = new TreeMap<>();
        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            if (!graph.containsKey(from)) {
                graph.put(from, new TreeSet<>());
            }
            if (!graph.containsKey(to)) {
                graph.put(to, new TreeSet<>());
            }
            graph.get(from).add(to);
        }
        return graph;
    }

    // Обратный (транспонированный) граф: каждое ребро from -> to становится to -> from
    static TreeMap<String, TreeSet<String>> reverseGraph(TreeMap<String, TreeSet<String>> graph) {
        TreeMap<String, TreeSet<String>> reversed = new TreeMap<>();
        for (String v : graph.keySet()) {
            reversed.put(v, new TreeSet<>()); // те же вершины, пока без рёбер
        }
        for (String from : graph.keySet()) {
            for (String to : graph.get(from)) {
                reversed.get(to).add(from); // разворачиваем ребро
            }
        }
        return reversed;
    }

    // Первый DFS: вершина добавляется в order только когда обработаны все её потомки
    static void dfsOrder(String v, TreeMap<String, TreeSet<String>> graph,
                         TreeSet<String> visited, ArrayList<String> order) {
        visited.add(v);
        for (String to : graph.get(v)) {
            if (!visited.contains(to)) {
                dfsOrder(to, graph, visited, order);
            }
        }
        order.add(v); // момент "выхода" из вершины
    }

    // Второй DFS: собирает все вершины, достижимые из v в обратном графе и ещё не посещённые,
    // это и есть одна компонента сильной связности
    static void dfsCollect(String v, TreeMap<String, TreeSet<String>> reversed,
                           TreeSet<String> visited, TreeSet<String> component) {
        visited.add(v);
        component.add(v);
        for (String to : reversed.get(v)) {
            if (!visited.contains(to)) {
                dfsCollect(to, reversed, visited, component);
            }
        }
    }
}
