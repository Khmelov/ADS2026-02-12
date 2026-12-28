package by.it.group510902.gordeev.lesson13;

import java.util.*;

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

        Map<String, List<String>> adj = new HashMap<>(); //прямой граф
        Map<String, List<String>> revAdj = new HashMap<>(); //транспонированный граф
        Set<String> vertices = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) {
                continue;
            }
            String u = parts[0].trim();
            String v = parts[1].trim();

            vertices.add(u);
            vertices.add(v);

            adj.putIfAbsent(u, new ArrayList<>());
            adj.putIfAbsent(v, new ArrayList<>());
            adj.get(u).add(v);

            revAdj.putIfAbsent(u, new ArrayList<>());
            revAdj.putIfAbsent(v, new ArrayList<>());
            revAdj.get(v).add(u);
        }

        //первый дфс по прямому графу
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, stack);
            }
        }

        //по транспонированному
        visited.clear();
        while (!stack.isEmpty()) {
            String v = stack.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfs2(v, revAdj, visited, component);

                Collections.sort(component);
                System.out.println(String.join("", component));
            }
        }
    }

    private static void dfs1(String u, Map<String, List<String>> adj, Set<String> visited, Deque<String> stack) {
        visited.add(u);
        for (String v : adj.get(u)) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, stack);
            }
        }
        stack.push(u);
    }

    private static void dfs2(String u, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(u);
        component.add(u);
        for (String v : revAdj.get(u)) {
            if (!visited.contains(v)) {
                dfs2(v, revAdj, visited, component);
            }
        }
    }
}