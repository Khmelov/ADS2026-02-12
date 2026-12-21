package lesson13;

import java.util.*;

public class GraphC {
    // First DFS pass: record vertices in order of completion.
    private static void finish(String v, Map<String, Set<String>> graph,
                               Set<String> visited, List<String> order) {
        if (!visited.add(v)) return;
        for (String next : graph.get(v))
            finish(next, graph, visited, order);
        order.add(v);
    }

    // Second DFS pass on the reversed graph: collect one SCC.
    private static void collect(String v, Map<String, Set<String>> reversed,
                                Map<String, Integer> componentOf, int id,
                                List<String> component) {
        if (componentOf.putIfAbsent(v, id) != null) return;
        component.add(v);
        for (String next : reversed.get(v))
            collect(next, reversed, componentOf, id, component);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();
        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Set<String>> reversed = new HashMap<>();

        if (!input.isEmpty()) {
            for (String edge : input.split(",")) {
                String[] pair = edge.trim().split("\\s*->\\s*");
                String from = pair[0].trim(), to = pair[1].trim();
                graph.putIfAbsent(from, new HashSet<>());
                graph.putIfAbsent(to, new HashSet<>());
                reversed.putIfAbsent(from, new HashSet<>());
                reversed.putIfAbsent(to, new HashSet<>());
                graph.get(from).add(to);
                reversed.get(to).add(from);
            }
        }

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String v : graph.keySet()) finish(v, graph, visited, order);
        Collections.reverse(order);

        Map<String, Integer> componentOf = new HashMap<>();
        List<List<String>> components = new ArrayList<>();
        for (String v : order) {
            if (!componentOf.containsKey(v)) {
                List<String> component = new ArrayList<>();
                collect(v, reversed, componentOf, components.size(), component);
                Collections.sort(component);
                components.add(component);
            }
        }

        // Build the condensation graph and output SCCs from sources to sinks.
        int n = components.size();
        List<Set<Integer>> dag = new ArrayList<>();
        int[] indegree = new int[n];
        for (int i = 0; i < n; i++) dag.add(new HashSet<>());
        for (String v : graph.keySet()) {
            int a = componentOf.get(v);
            for (String next : graph.get(v)) {
                int b = componentOf.get(next);
                if (a != b && dag.get(a).add(b)) indegree[b]++;
            }
        }

        PriorityQueue<Integer> queue = new PriorityQueue<>(
                Comparator.comparing(i -> components.get(i).get(0)));
        for (int i = 0; i < n; i++) if (indegree[i] == 0) queue.add(i);
        while (!queue.isEmpty()) {
            int id = queue.poll();
            System.out.println(String.join("", components.get(id)));
            for (int next : dag.get(id))
                if (--indegree[next] == 0) queue.add(next);
        }
    }
}
// нахожу группы взаимно достижимых вершин алгоритмом Косарайю.