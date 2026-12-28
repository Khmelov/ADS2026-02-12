package by.it.group551004.yakhnin.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine().trim();
        sc.close();

        Map<Character, List<Character>> adj = new TreeMap<>();
        Set<Character> nodes = new TreeSet<>();

        for (String part : line.split(",")) {
            String[] lr = part.trim().split("->");
            char u = lr[0].trim().charAt(0);
            char v = lr[1].trim().charAt(0);
            nodes.add(u);
            nodes.add(v);
            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            adj.computeIfAbsent(v, k -> new ArrayList<>());
        }

        List<Character> order = new ArrayList<>();
        Set<Character> visited = new HashSet<>();
        for (char n : nodes) {
            if (!visited.contains(n)) dfs1(n, adj, visited, order);
        }

        Map<Character, List<Character>> radj = new TreeMap<>();
        for (char n : nodes) radj.put(n, new ArrayList<>());
        for (Map.Entry<Character, List<Character>> e : adj.entrySet()) {
            for (char v : e.getValue()) {
                radj.get(v).add(e.getKey());
            }
        }

        visited.clear();
        List<List<Character>> sccs = new ArrayList<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            char n = order.get(i);
            if (!visited.contains(n)) {
                List<Character> comp = new ArrayList<>();
                dfs2(n, radj, visited, comp);
                Collections.sort(comp);
                sccs.add(comp);
            }
        }

        int m = sccs.size();
        int[] compId = new int[128];
        Arrays.fill(compId, -1);
        for (int i = 0; i < m; i++) {
            for (char c : sccs.get(i)) compId[c] = i;
        }

        boolean[][] edge = new boolean[m][m];
        for (Map.Entry<Character, List<Character>> e : adj.entrySet()) {
            int cu = compId[e.getKey()];
            for (char v : e.getValue()) {
                int cv = compId[v];
                if (cu != cv) edge[cu][cv] = true;
            }
        }


        int[] indeg = new int[m];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < m; j++)
                if (edge[i][j]) indeg[j]++;

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> sccs.get(a).get(0) - sccs.get(b).get(0));
        for (int i = 0; i < m; i++) if (indeg[i] == 0) pq.add(i);

        List<Integer> topo = new ArrayList<>();
        while (!pq.isEmpty()) {
            int u = pq.poll();
            topo.add(u);
            for (int v = 0; v < m; v++) {
                if (edge[u][v]) {
                    indeg[v]--;
                    if (indeg[v] == 0) pq.add(v);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < topo.size(); i++) {
            if (i > 0) sb.append('\n');
            for (char c : sccs.get(topo.get(i))) sb.append(c);
        }
        System.out.println(sb);
    }

    private static void dfs1(char u, Map<Character, List<Character>> adj,
                             Set<Character> visited, List<Character> order) {
        visited.add(u);
        for (char v : adj.getOrDefault(u, Collections.emptyList())) {
            if (!visited.contains(v)) dfs1(v, adj, visited, order);
        }
        order.add(u);
    }

    private static void dfs2(char u, Map<Character, List<Character>> radj,
                             Set<Character> visited, List<Character> comp) {
        visited.add(u);
        comp.add(u);
        for (char v : radj.getOrDefault(u, Collections.emptyList())) {
            if (!visited.contains(v)) dfs2(v, radj, visited, comp);
        }
    }
}
