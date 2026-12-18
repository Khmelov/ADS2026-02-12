package by.it.group551003.kovalchuk.lesson13;

import java.util.*;

public class GraphC {

    static Map<String, List<String>> graph = new HashMap<>();
    static Map<String, List<String>> reverseGraph = new HashMap<>();
    static Set<String> visited = new HashSet<>();
    static Stack<String> stack = new Stack<>();

    static void dfs1(String v) {
        visited.add(v);

        for (String next : graph.get(v)) {
            if (!visited.contains(next)) {
                dfs1(next);
            }
        }

        stack.push(v);
    }

    static void dfs2(String v, List<String> component) {
        visited.add(v);
        component.add(v);

        for (String next : reverseGraph.get(v)) {
            if (!visited.contains(next)) {
                dfs2(next, component);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String input = sc.nextLine();

        String[] edges = input.split(", ");

        Set<String> vertices = new HashSet<>();

        for (String edge : edges) {
            String[] parts = edge.split("->");

            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            reverseGraph.putIfAbsent(from, new ArrayList<>());
            reverseGraph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
            reverseGraph.get(to).add(from);

            vertices.add(from);
            vertices.add(to);
        }

        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfs1(v);
            }
        }

        visited.clear();

        while (!stack.isEmpty()) {
            String v = stack.pop();

            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();

                dfs2(v, component);

                Collections.sort(component);

                for (String s : component) {
                    System.out.print(s);
                }
                System.out.println();
            }
        }
    }
}
