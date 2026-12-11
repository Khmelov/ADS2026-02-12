package by.it.group510902.zenkovich.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();

        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Set<String>> reverseGraph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);
                graph.computeIfAbsent(from, k -> new HashSet<>()).add(to);
                reverseGraph.computeIfAbsent(to, k -> new HashSet<>()).add(from);
            }
        }

        List<String> sortedVertices = new ArrayList<>(allVertices);
        Collections.sort(sortedVertices);

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();

        for (String v : sortedVertices) {
            if (!visited.contains(v)) {
                dfs1(v, graph, visited, order);
            }
        }

        Collections.reverse(order);

        visited.clear();
        List<List<String>> components = new ArrayList<>();

        for (String v : order) {
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfs2(v, reverseGraph, visited, component);
                Collections.sort(component);
                components.add(component);
            }
        }

        Map<String, Integer> componentId = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            for (String v : components.get(i)) {
                componentId.put(v, i);
            }
        }

        Map<Integer, Set<Integer>> dag = new HashMap<>();
        Map<Integer, Integer> inDegree = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            dag.put(i, new HashSet<>());
            inDegree.put(i, 0);
        }

        for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
            String from = entry.getKey();
            int fromId = componentId.get(from);
            for (String to : entry.getValue()) {
                int toId = componentId.get(to);
                if (fromId != toId && dag.get(fromId).add(toId)) {
                    inDegree.put(toId, inDegree.get(toId) + 1);
                }
            }
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> {
            String firstA = components.get(a).get(0);
            String firstB = components.get(b).get(0);
            return firstA.compareTo(firstB);
        });

        for (int i = 0; i < components.size(); i++) {
            if (inDegree.get(i) == 0) {
                pq.add(i);
            }
        }

        List<Integer> componentOrder = new ArrayList<>();
        while (!pq.isEmpty()) {
            int current = pq.poll();
            componentOrder.add(current);
            for (int neighbor : dag.get(current)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    pq.add(neighbor);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int id : componentOrder) {
            for (String v : components.get(id)) {
                sb.append(v);
            }
            sb.append("\n");
        }
        System.out.print(sb.toString());
    }

    private static void dfs1(String node, Map<String, Set<String>> graph, Set<String> visited, List<String> order) {
        visited.add(node);
        for (String neighbor : graph.getOrDefault(node, Collections.emptySet())) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, graph, visited, order);
            }
        }
        order.add(node);
    }

    private static void dfs2(String node, Map<String, Set<String>> reverseGraph, Set<String> visited, List<String> component) {
        visited.add(node);
        component.add(node);
        for (String neighbor : reverseGraph.getOrDefault(node, Collections.emptySet())) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, reverseGraph, visited, component);
            }
        }
    }
}
