package by.it.group551003.meshchenko.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";

        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Set<String>> radj = new TreeMap<>();
        Set<String> allVertices = new TreeSet<>();

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] edge = part.split("->");
            if (edge.length < 2) continue;
            String from = edge[0].trim();
            String to = edge[1].trim();
            if (from.isEmpty() || to.isEmpty()) continue;

            adj.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            radj.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            allVertices.add(from);
            allVertices.add(to);
        }

        Set<String> visited = new HashSet<>();
        Deque<String> order = new ArrayDeque<>();

        for (String v : allVertices) {
            if (!visited.contains(v)) dfs1(v, adj, visited, order);
        }

        Map<String, Integer> compId = new HashMap<>();
        List<List<String>> components = new ArrayList<>();

        while (!order.isEmpty()) {
            String v = order.pollLast();
            if (!compId.containsKey(v)) {
                List<String> comp = new ArrayList<>();
                dfs2(v, radj, compId, components.size(), comp);
                Collections.sort(comp);
                components.add(comp);
            }
        }

        int n = components.size();
        List<Set<Integer>> cadj = new ArrayList<>();
        for (int i = 0; i < n; i++) cadj.add(new TreeSet<>());
        int[] indeg = new int[n];

        Map<Integer, String> minVertex = new HashMap<>();
        for (Map.Entry<String, Integer> e : compId.entrySet()) {
            int c = e.getValue();
            String v = e.getKey();
            if (!minVertex.containsKey(c) || v.compareTo(minVertex.get(c)) < 0) {
                minVertex.put(c, v);
            }
        }

        for (Map.Entry<String, Set<String>> e : adj.entrySet()) {
            int fromC = compId.get(e.getKey());
            for (String to : e.getValue()) {
                int toC = compId.get(to);
                if (fromC != toC && cadj.get(fromC).add(toC)) {
                    indeg[toC]++;
                }
            }
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>(
                (a, b) -> minVertex.get(a).compareTo(minVertex.get(b))
        );
        for (int i = 0; i < n; i++) if (indeg[i] == 0) pq.add(i);

        List<Integer> topoOrder = new ArrayList<>();
        while (!pq.isEmpty()) {
            int u = pq.poll();
            topoOrder.add(u);
            for (int v : cadj.get(u)) {
                if (--indeg[v] == 0) pq.add(v);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int c : topoOrder) {
            sb.append(String.join("", components.get(c))).append("\n");
        }
        System.out.print(sb.toString());
    }

    private static void dfs1(String u, Map<String, Set<String>> adj,
                             Set<String> visited, Deque<String> order) {
        visited.add(u);
        for (String v : adj.getOrDefault(u, Collections.emptySet())) {
            if (!visited.contains(v)) dfs1(v, adj, visited, order);
        }
        order.addLast(u);
    }

    private static void dfs2(String u, Map<String, Set<String>> radj,
                             Map<String, Integer> compId, int id, List<String> comp) {
        compId.put(u, id);
        comp.add(u);
        for (String v : radj.getOrDefault(u, Collections.emptySet())) {
            if (!compId.containsKey(v)) dfs2(v, radj, compId, id, comp);
        }
    }
}