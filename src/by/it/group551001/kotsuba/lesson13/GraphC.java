package by.it.group551001.kotsuba.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StringBuilder sb = new StringBuilder();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(line);
            }
        }
        String input = sb.toString();
        if (input.isEmpty()) return;

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Set<String>> revAdj = new HashMap<>();
        Set<String> allNodes = new TreeSet<>();

        // 1. Парсинг рёбер
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                allNodes.add(from);
                allNodes.add(to);

                adj.computeIfAbsent(from, k -> new HashSet<>()).add(to);
                adj.computeIfAbsent(to, k -> new HashSet<>());

                revAdj.computeIfAbsent(to, k -> new HashSet<>()).add(from);
                revAdj.computeIfAbsent(from, k -> new HashSet<>());
            }
        }

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String node : allNodes) {
            if (!visited.contains(node)) {
                dfsOrder(node, adj, visited, order);
            }
        }

        visited.clear();
        List<List<String>> components = new ArrayList<>();
        Map<String, Integer> compOf = new HashMap<>();

        for (int i = order.size() - 1; i >= 0; i--) {
            String node = order.get(i);
            if (!visited.contains(node)) {
                List<String> comp = new ArrayList<>();
                dfsRev(node, revAdj, visited, comp);
                Collections.sort(comp);

                int compIdx = components.size();
                components.add(comp);
                for (String v : comp) {
                    compOf.put(v, compIdx);
                }
            }
        }

        int k = components.size();
        String[] compNames = new String[k];
        for (int i = 0; i < k; i++) {
            StringBuilder name = new StringBuilder();
            for (String v : components.get(i)) {
                name.append(v);
            }
            compNames[i] = name.toString();
        }

        Map<Integer, Set<Integer>> dagAdj = new HashMap<>();
        int[] inDegree = new int[k];
        for (int i = 0; i < k; i++) {
            dagAdj.put(i, new HashSet<>());
        }

        for (String u : allNodes) {
            int cu = compOf.get(u);
            for (String v : adj.getOrDefault(u, Collections.emptySet())) {
                int cv = compOf.get(v);
                if (cu != cv) {
                    if (dagAdj.get(cu).add(cv)) {
                        inDegree[cv]++;
                    }
                }
            }
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparing(i -> compNames[i]));
        for (int i = 0; i < k; i++) {
            if (inDegree[i] == 0) {
                pq.add(i);
            }
        }

        while (!pq.isEmpty()) {
            int cur = pq.poll();
            System.out.println(compNames[cur]);
            for (int next : dagAdj.get(cur)) {
                inDegree[next]--;
                if (inDegree[next] == 0) {
                    pq.add(next);
                }
            }
        }
    }

    private static void dfsOrder(String u, Map<String, Set<String>> adj, Set<String> visited, List<String> order) {
        visited.add(u);
        for (String v : adj.getOrDefault(u, Collections.emptySet())) {
            if (!visited.contains(v)) {
                dfsOrder(v, adj, visited, order);
            }
        }
        order.add(u);
    }

    private static void dfsRev(String u, Map<String, Set<String>> revAdj, Set<String> visited, List<String> comp) {
        visited.add(u);
        comp.add(u);
        for (String v : revAdj.getOrDefault(u, Collections.emptySet())) {
            if (!visited.contains(v)) {
                dfsRev(v, revAdj, visited, comp);
            }
        }
    }
}