package by.it.group551003.khomich.lesson13;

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
        Map<String, Set<String>> rev = new HashMap<>();
        Set<String> allNodes = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length == 2) {
                String from = parts[0].trim();
                String to = parts[1].trim();

                allNodes.add(from);
                allNodes.add(to);

                adj.putIfAbsent(from, new HashSet<>());
                adj.putIfAbsent(to, new HashSet<>());
                rev.putIfAbsent(from, new HashSet<>());
                rev.putIfAbsent(to, new HashSet<>());

                adj.get(from).add(to);
                rev.get(to).add(from);
            }
        }

        // шаг 1: порядок завершения (Косараджу)
        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String node : allNodes)
            if (!visited.contains(node))
                dfsOrder(node, adj, visited, order);

        // шаг 2: DFS по обратному графу — выделяем SCC
        visited.clear();
        List<List<String>> components = new ArrayList<>();
        Map<String, Integer> compOf = new HashMap<>();

        for (int i = order.size() - 1; i >= 0; i--) {
            String node = order.get(i);
            if (!visited.contains(node)) {
                List<String> comp = new ArrayList<>();
                dfsRev(node, rev, visited, comp);
                Collections.sort(comp);
                int compIdx = components.size();
                components.add(comp);
                for (String v : comp)
                    compOf.put(v, compIdx);
            }
        }

        // шаг 3: строим конденсацию
        int k = components.size();
        String[] compNames = new String[k];
        for (int i = 0; i < k; i++) {
            StringBuilder name = new StringBuilder();
            for (String v : components.get(i))
                name.append(v);
            compNames[i] = name.toString();
        }

        Map<Integer, Set<Integer>> dagAdj = new HashMap<>();
        int[] dagIn = new int[k];
        for (int i = 0; i < k; i++)
            dagAdj.put(i, new HashSet<>());

        for (String u : allNodes) {
            int cu = compOf.get(u);
            for (String v : adj.getOrDefault(u, Collections.emptySet())) {
                int cv = compOf.get(v);
                if (cu != cv)
                    if (dagAdj.get(cu).add(cv))
                        dagIn[cv]++;
            }
        }

        // шаг 4: топосортировка конденсации (алгоритм Кана)
        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparing(i -> compNames[i]));
        for (int i = 0; i < k; i++)
            if (dagIn[i] == 0)
                pq.add(i);

        while (!pq.isEmpty()) {
            int cur = pq.poll();
            System.out.println(compNames[cur]);
            for (int next : dagAdj.get(cur)) {
                dagIn[next]--;
                if (dagIn[next] == 0)
                    pq.add(next);
            }
        }
    }

    private static void dfsOrder(String u, Map<String, Set<String>> adj, Set<String> visited, List<String> order) {
        visited.add(u);
        for (String v : adj.getOrDefault(u, Collections.emptySet()))
            if (!visited.contains(v))
                dfsOrder(v, adj, visited, order);
        order.add(u);
    }

    private static void dfsRev(String u, Map<String, Set<String>> rev, Set<String> visited, List<String> comp) {
        visited.add(u);
        comp.add(u);
        for (String v : rev.getOrDefault(u, Collections.emptySet()))
            if (!visited.contains(v))
                dfsRev(v, rev, visited, comp);
    }
}