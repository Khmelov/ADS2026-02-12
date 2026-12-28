package by.it.group510901.gur.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, List<String>> revAdj = new HashMap<>();
        Set<String> allNodes = new TreeSet<>();

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            String from = parts[0];
            String to = parts[1];
            allNodes.add(from);
            allNodes.add(to);
            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            revAdj.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
        }

        Set<String> visited = new HashSet<>();
        Stack<String> stack = new Stack<>();

        for (String node : allNodes) {
            if (!visited.contains(node)) {
                dfs1(node, adj, visited, stack);
            }
        }

        visited.clear();
        Map<String, Integer> compId = new HashMap<>();
        List<String> compStrings = new ArrayList<>();

        while (!stack.isEmpty()) {
            String node = stack.pop();
            if (!visited.contains(node)) {
                List<String> component = new ArrayList<>();
                dfs2(node, revAdj, visited, component);
                Collections.sort(component);
                int id = compStrings.size();
                compStrings.add(String.join("", component));
                for (String n : component) {
                    compId.put(n, id);
                }
            }
        }

        int numComps = compStrings.size();
        Map<Integer, Set<Integer>> dag = new HashMap<>();
        int[] inDegree = new int[numComps];

        for (String u : allNodes) {
            for (String v : adj.getOrDefault(u, Collections.emptyList())) {
                int idU = compId.get(u);
                int idV = compId.get(v);
                if (idU != idV) {
                    if (dag.computeIfAbsent(idU, k -> new HashSet<>()).add(idV)) {
                        inDegree[idV]++;
                    }
                }
            }
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> compStrings.get(a).compareTo(compStrings.get(b)));
        for (int i = 0; i < numComps; i++) {
            if (inDegree[i] == 0) {
                pq.add(i);
            }
        }

        while (!pq.isEmpty()) {
            int curr = pq.poll();
            System.out.println(compStrings.get(curr));
            if (dag.containsKey(curr)) {
                for (int next : dag.get(curr)) {
                    inDegree[next]--;
                    if (inDegree[next] == 0) {
                        pq.add(next);
                    }
                }
            }
        }
    }

    static void dfs1(String node, Map<String, List<String>> adj, Set<String> visited, Stack<String> stack) {
        visited.add(node);
        for (String neighbor : adj.getOrDefault(node, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, adj, visited, stack);
            }
        }
        stack.push(node);
    }

    static void dfs2(String node, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(node);
        component.add(node);
        for (String neighbor : revAdj.getOrDefault(node, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, revAdj, visited, component);
            }
        }
    }
}