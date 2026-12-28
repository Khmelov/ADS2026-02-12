package by.it.group551004.yurkovich.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return;
        }

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, List<String>> revAdj = new HashMap<>();
        Set<String> vertices = new TreeSet<>();

        for (String rawEdge : line.split(",")) {
            String edge = rawEdge.trim();
            if (edge.isEmpty()) {
                continue;
            }
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            vertices.add(from);
            vertices.add(to);
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            adj.putIfAbsent(to, new ArrayList<>());
            revAdj.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
            revAdj.putIfAbsent(from, new ArrayList<>());
        }

        Set<String> visited = new HashSet<>();
        Deque<String> finishOrder = new ArrayDeque<>();
        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfsOrder(v, adj, visited, finishOrder);
            }
        }

        visited.clear();
        List<String> sccNames = new ArrayList<>();
        Map<String, Integer> nodeToScc = new HashMap<>();
        while (!finishOrder.isEmpty()) {
            String start = finishOrder.pop();
            if (!visited.contains(start)) {
                List<String> component = new ArrayList<>();
                dfsCollect(start, revAdj, visited, component);
                Collections.sort(component);
                String name = String.join("", component);
                int sccId = sccNames.size();
                sccNames.add(name);
                for (String v : component) {
                    nodeToScc.put(v, sccId);
                }
            }
        }

        int sccCount = sccNames.size();
        List<Set<Integer>> dag = new ArrayList<>(sccCount);
        int[] inDegree = new int[sccCount];
        for (int i = 0; i < sccCount; i++) {
            dag.add(new HashSet<>());
        }
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            int uScc = nodeToScc.get(entry.getKey());
            for (String next : entry.getValue()) {
                int vScc = nodeToScc.get(next);
                if (uScc != vScc && dag.get(uScc).add(vScc)) {
                    inDegree[vScc]++;
                }
            }
        }

        PriorityQueue<Integer> ready = new PriorityQueue<>(Comparator.comparing(sccNames::get));
        for (int i = 0; i < sccCount; i++) {
            if (inDegree[i] == 0) {
                ready.add(i);
            }
        }

        StringBuilder sb = new StringBuilder();
        while (!ready.isEmpty()) {
            int cur = ready.poll();
            sb.append(sccNames.get(cur)).append('\n');
            for (int next : dag.get(cur)) {
                if (--inDegree[next] == 0) {
                    ready.add(next);
                }
            }
        }
        System.out.print(sb);
    }

    private static void dfsOrder(String v, Map<String, List<String>> adj, Set<String> visited, Deque<String> order) {
        visited.add(v);
        for (String next : adj.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(next)) {
                dfsOrder(next, adj, visited, order);
            }
        }
        order.push(v);
    }

    private static void dfsCollect(String v, Map<String, List<String>> revAdj, Set<String> visited, List<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String next : revAdj.getOrDefault(v, Collections.emptyList())) {
            if (!visited.contains(next)) {
                dfsCollect(next, revAdj, visited, comp);
            }
        }
    }
}
