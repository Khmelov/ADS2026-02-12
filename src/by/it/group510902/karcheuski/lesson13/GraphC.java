package by.it.group510902.karcheuski.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, List<String>> revAdj = new HashMap<>();
        Set<String> allVertices = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;

            String from = parts[0].trim();
            String to = parts[1].trim();

            allVertices.add(from);
            allVertices.add(to);

            adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            revAdj.computeIfAbsent(to, k -> new ArrayList<>()).add(from);
        }

        Set<String> visited = new HashSet<>();
        Stack<String> stack = new Stack<>();

        for (String v : allVertices) {
            if (!visited.contains(v)) {
                dfs1(v, adj, visited, stack);
            }
        }

        visited.clear();
        List<List<String>> components = new ArrayList<>();

        while (!stack.isEmpty()) {
            String v = stack.pop();
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfs2(v, revAdj, visited, component);
                Collections.sort(component);
                components.add(component);
            }
        }

        Map<String, Integer> vertexToComp = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            for (String v : components.get(i)) {
                vertexToComp.put(v, i);
            }
        }

        int numComps = components.size();
        Set<Integer>[] compAdj = new HashSet[numComps];
        for (int i = 0; i < numComps; i++) {
            compAdj[i] = new HashSet<>();
        }

        for (String u : adj.keySet()) {
            for (String v : adj.get(u)) {
                int cu = vertexToComp.get(u);
                int cv = vertexToComp.get(v);
                if (cu != cv) {
                    compAdj[cu].add(cv);
                }
            }
        }

        Set<Integer> sources = new HashSet<>();
        Set<Integer> sinks = new HashSet<>();
        for (int i = 0; i < numComps; i++) {
            boolean hasIn = false;
            boolean hasOut = false;
            for (int j = 0; j < numComps; j++) {
                if (i == j) continue;
                if (compAdj[j].contains(i)) hasIn = true;
                if (compAdj[i].contains(j)) hasOut = true;
            }
            if (!hasIn) sources.add(i);
            if (!hasOut) sinks.add(i);
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> {
            String minA = components.get(a).get(0);
            String minB = components.get(b).get(0);
            return minA.compareTo(minB);
        });

        int[] inDegree = new int[numComps];
        for (int i = 0; i < numComps; i++) {
            for (int neighbor : compAdj[i]) {
                inDegree[neighbor]++;
            }
        }

        for (int i = 0; i < numComps; i++) {
            if (inDegree[i] == 0) {
                pq.add(i);
            }
        }

        List<Integer> sortedComps = new ArrayList<>();
        while (!pq.isEmpty()) {
            int c = pq.poll();
            sortedComps.add(c);
            for (int neighbor : compAdj[c]) {
                inDegree[neighbor]--;
                if (inDegree[neighbor] == 0) {
                    pq.add(neighbor);
                }
            }
        }

        for (int compIndex : sortedComps) {
            List<String> comp = components.get(compIndex);
            StringBuilder sb = new StringBuilder();
            for (String v : comp) {
                sb.append(v);
            }
            System.out.println(sb.toString());
        }
    }

    private static void dfs1(String v, Map<String, List<String>> adj, Set<String> visited, Stack<String> stack) {
        visited.add(v);
        if (adj.containsKey(v)) {
            for (String neighbor : adj.get(v)) {
                if (!visited.contains(neighbor)) {
                    dfs1(neighbor, adj, visited, stack);
                }
            }
        }
        stack.push(v);
    }

    private static void dfs2(String v, Map<String, List<String>> revAdj, Set<String> visited, List<String> component) {
        visited.add(v);
        component.add(v);
        if (revAdj.containsKey(v)) {
            for (String neighbor : revAdj.get(v)) {
                if (!visited.contains(neighbor)) {
                    dfs2(neighbor, revAdj, visited, component);
                }
            }
        }
    }
}
