package by.it.group510902.shimul.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;

public class GraphC {
    private static int timer = 0;

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine();
        if (line == null || line.trim().isEmpty()) {
            return;
        }


        Map<String, List<String>> adj = new HashMap<>();
        Set<String> allVertices = new TreeSet<>();

        String[] pairs = line.split(",");
        for (String pair : pairs) {
            pair = pair.trim();
            if (pair.isEmpty()) continue;
            String[] parts = pair.split("->");
            String u = parts[0].trim();
            String v = parts[1].trim();
            allVertices.add(u);
            allVertices.add(v);
            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
        }

        for (String v : allVertices) {
            adj.putIfAbsent(v, new ArrayList<>());
        }


        List<List<String>> sccs = tarjan(allVertices, adj);


        Map<String, Integer> vertexToScc = new HashMap<>();
        for (int i = 0; i < sccs.size(); i++) {
            for (String v : sccs.get(i)) {
                vertexToScc.put(v, i);
            }
        }


        int n = sccs.size();
        List<Set<Integer>> condAdj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            condAdj.add(new HashSet<>());
        }

        for (String u : adj.keySet()) {
            int uScc = vertexToScc.get(u);
            for (String v : adj.get(u)) {
                int vScc = vertexToScc.get(v); //смотрим номера компонент
                if (uScc != vScc) {
                    condAdj.get(uScc).add(vScc);
                }
            }
        }


        List<Integer> sortedSccs = topologicalSort(n, condAdj, sccs);


        for (int sccIdx : sortedSccs) {
            List<String> comp = new ArrayList<>(sccs.get(sccIdx));
            Collections.sort(comp);
            StringBuilder sb = new StringBuilder();
            for (String v : comp) {
                sb.append(v);
            }
            System.out.println(sb.toString());
        }
    }

    private static List<List<String>> tarjan(Set<String> vertices, Map<String, List<String>> adj) {
        Map<String, Integer> disc = new HashMap<>();
        Map<String, Integer> low = new HashMap<>();
        Stack<String> stack = new Stack<>();
        Set<String> inStack = new HashSet<>();
        List<List<String>> sccs = new ArrayList<>();
        timer = 0;

        for (String v : vertices) {
            if (!disc.containsKey(v)) {
                tarjanDFS(v, adj, disc, low, stack, inStack, sccs);
            }
        }
        return sccs;
    }

    private static void tarjanDFS(String u, Map<String, List<String>> adj,
                                  Map<String, Integer> disc, Map<String, Integer> low,
                                  Stack<String> stack, Set<String> inStack,
                                  List<List<String>> sccs) {
        disc.put(u, ++timer);
        low.put(u, disc.get(u));
        stack.push(u);
        inStack.add(u);

        for (String v : adj.get(u)) {
            if (!disc.containsKey(v)) {
                tarjanDFS(v, adj, disc, low, stack, inStack, sccs); // дотянуться до старой
                low.put(u, Math.min(low.get(u), low.get(v)));
            } else if (inStack.contains(v)) {
                low.put(u, Math.min(low.get(u), disc.get(v))); // нашли стрелку в прелка
            }
        }

        if (low.get(u).equals(disc.get(u))) {
            List<String> scc = new ArrayList<>();
            while (true) {
                String v = stack.pop();
                inStack.remove(v);
                scc.add(v);
                if (v.equals(u)) {
                    break;
                }
            }
            sccs.add(scc);
        }
    }

    private static List<Integer> topologicalSort(int n, List<Set<Integer>> condAdj, List<List<String>> sccs) {
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) {
            for (int v : condAdj.get(i)) {
                inDegree[v]++;
            }
        }

        String[] minVerts = new String[n];
        for (int i = 0; i < n; i++) {
            String minV = null;
            for (String v : sccs.get(i)) {
                if (minV == null || v.compareTo(minV) < 0) {
                    minV = v;
                }
            }
            minVerts[i] = minV;
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparing(i -> minVerts[i]));
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                pq.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!pq.isEmpty()) {
            int u = pq.poll();
            order.add(u);
            for (int v : condAdj.get(u)) {
                inDegree[v]--;
                if (inDegree[v] == 0) {
                    pq.offer(v);
                }
            }
        }
        return order;
    }
}