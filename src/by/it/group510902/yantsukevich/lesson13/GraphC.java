package by.it.group510902.yantsukevich.lesson13;

import java.util.*;

public class GraphC {

    static Map<Character, List<Character>> graph = new HashMap<>();
    static Map<Character, List<Character>> reversedGraph = new HashMap<>();

    static Set<Character> visited = new HashSet<>();
    static List<Character> order = new ArrayList<>();


    static void dfs1(char vertex) {
        visited.add(vertex);

        for (char next : graph.get(vertex)) {
            if (!visited.contains(next)) {
                dfs1(next);
            }
        }

        order.add(vertex);
    }

    static void dfs2(char vertex, List<Character> component) {
        visited.add(vertex);
        component.add(vertex);

        for (char next : reversedGraph.get(vertex)) {
            if (!visited.contains(next)) {
                dfs2(next, component);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        // Строим исходный граф
        for (String edge : input.split(", ")) {
            char from = edge.charAt(0);
            char to = edge.charAt(3);

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
        }

        // Первый DFS
        for (char vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex);
            }
        }

        // Строим обратный граф
        for (char vertex : graph.keySet()) {
            reversedGraph.put(vertex, new ArrayList<>());
        }

        for (char vertex : graph.keySet()) {
            for (char next : graph.get(vertex)) {
                reversedGraph.get(next).add(vertex);
            }
        }

        // Второй DFS
        visited.clear();

        Collections.reverse(order);

        for (char vertex : order) {
            if (!visited.contains(vertex)) {
                List<Character> component = new ArrayList<>();

                dfs2(vertex, component);

                Collections.sort(component);

                StringBuilder result = new StringBuilder();

                for (char v : component) {
                    result.append(v);
                }

                System.out.println(result);
            }
        }
    }
}
