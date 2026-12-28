package by.it.group551003.sysoev.lesson13;

import java.util.*;

public class GraphC {
    static Map<String, Set<String>> graph = new TreeMap<>();
    static Map<String, Set<String>> reverse = new TreeMap<>();
    static Set<String> visited = new HashSet<>();
    static List<String> order = new ArrayList<>();

    static void dfs1(String v) {
        visited.add(v);
        for (String u : graph.get(v)) {
            if (!visited.contains(u)) dfs1(u);
        }
        order.add(v);
    }

    static void dfs2(String v, Set<String> component) {
        visited.add(v);
        component.add(v);
        for (String u : reverse.get(v)) {
            if (!visited.contains(u)) dfs2(u, component);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        for (String edge : sc.nextLine().split(",")) {
            String[] v = edge.trim().split("\\s*->\\s*");
            graph.putIfAbsent(v[0], new TreeSet<>());
            graph.putIfAbsent(v[1], new TreeSet<>());
            reverse.putIfAbsent(v[0], new TreeSet<>());
            reverse.putIfAbsent(v[1], new TreeSet<>());
            graph.get(v[0]).add(v[1]);
            reverse.get(v[1]).add(v[0]);
        }

        for (String v : graph.keySet()) {
            if (!visited.contains(v)) dfs1(v);
        }

        visited.clear();
        List<String> components = new ArrayList<>();
        Map<String, Integer> id = new HashMap<>();

        Collections.reverse(order);

        for (String v : order) {
            if (!visited.contains(v)) {
                Set<String> component = new TreeSet<>();
                dfs2(v, component);
                StringBuilder s = new StringBuilder();
                for (String x : component) {
                    s.append(x);
                    id.put(x, components.size());
                }
                components.add(s.toString());
            }
        }

        List<Set<Integer>> dag = new ArrayList<>();
        int[] degree = new int[components.size()];

        for (int i = 0; i < components.size(); i++) {
            dag.add(new HashSet<>());
        }

        for (String v : graph.keySet()) {
            for (String u : graph.get(v)) {
                int a = id.get(v);
                int b = id.get(u);
                if (a != b && dag.get(a).add(b)) degree[b]++;
            }
        }

        PriorityQueue<Integer> queue = new PriorityQueue<>(
                Comparator.comparing(components::get)
        );

        for (int i = 0; i < degree.length; i++) {
            if (degree[i] == 0) queue.add(i);
        }

        StringBuilder result = new StringBuilder();

        while (!queue.isEmpty()) {
            int v = queue.poll();
            result.append(components.get(v)).append('\n');

            for (int u : dag.get(v)) {
                if (--degree[u] == 0) queue.add(u);
            }
        }

        System.out.print(result);
    }
}