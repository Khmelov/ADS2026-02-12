package by.it.group551001.kondratiev.lesson13;

import java.util.*;

public class GraphC {

    static Map<Character, List<Character>> graph = new TreeMap<>();
    static Map<Character, List<Character>> reversedGraph = new TreeMap<>();

    static Set<Character> visited = new HashSet<>();
    static List<Character> order = new ArrayList<>();

    // Первый DFS: формируем порядок выхода из вершин
    static void dfs1(char v) {
        visited.add(v);

        for (char u : graph.get(v)) {
            if (!visited.contains(u)) {
                dfs1(u);
            }
        }

        order.add(v);
    }

    // Второй DFS: находим компоненту сильной связности
    static void dfs2(char v, TreeSet<Character> component) {
        visited.add(v);
        component.add(v);

        for (char u : reversedGraph.get(v)) {
            if (!visited.contains(u)) {
                dfs2(u, component);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String input = sc.nextLine();

        // Создаём граф
        String[] edges = input.split(",");

        for (String edge : edges) {
            String[] vertices = edge.trim().split("->");

            char from = vertices[0].trim().charAt(0);
            char to = vertices[1].trim().charAt(0);

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            reversedGraph.putIfAbsent(from, new ArrayList<>());
            reversedGraph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
            reversedGraph.get(to).add(from);
        }

        // Первый проход DFS
        for (char v : graph.keySet()) {
            if (!visited.contains(v)) {
                dfs1(v);
            }
        }

        // Второй проход DFS по обратному графу
        visited.clear();
        Collections.reverse(order);

        List<TreeSet<Character>> components = new ArrayList<>();

        for (char v : order) {
            if (!visited.contains(v)) {
                TreeSet<Character> component = new TreeSet<>();
                dfs2(v, component);
                components.add(component);
            }
        }

        // Вывод компонент
        for (TreeSet<Character> component : components) {
            for (char v : component) {
                System.out.print(v);
            }
            System.out.println();
        }
    }
}
