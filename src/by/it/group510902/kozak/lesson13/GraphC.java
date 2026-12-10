package by.it.group510902.kozak.lesson13;


import java.util.*;

public class GraphC {

    static Map<String, Set<String>> graph = new TreeMap<>();
    static Map<String, Set<String>> reverseGraph = new TreeMap<>();

    static Set<String> visited = new HashSet<>();
    static List<String> order = new ArrayList<>();


    static void dfs1(String vertex) {
        visited.add(vertex);

        for (String neighbor : graph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor);
            }
        }


        order.add(vertex);
    }

    static void dfs2(String vertex, Set<String> component) {
        visited.add(vertex);
        component.add(vertex);

        for (String neighbor : reverseGraph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, component);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String input = scanner.nextLine();


        String[] edges = input.split(",\\s*");

        for (String edge : edges) {
            String[] vertices = edge.split("\\s*->\\s*");

            String from = vertices[0];
            String to = vertices[1];

            graph.putIfAbsent(from, new TreeSet<>());
            graph.putIfAbsent(to, new TreeSet<>());

            reverseGraph.putIfAbsent(from, new TreeSet<>());
            reverseGraph.putIfAbsent(to, new TreeSet<>());

            graph.get(from).add(to);

            reverseGraph.get(to).add(from);
        }

        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex);
            }
        }

        visited.clear();

        Collections.reverse(order);

        for (String vertex : order) {
            if (!visited.contains(vertex)) {
                Set<String> component = new TreeSet<>();

                dfs2(vertex, component);

                for (String v : component) {
                    System.out.print(v);
                }

                System.out.println();
            }
        }
    }
}
