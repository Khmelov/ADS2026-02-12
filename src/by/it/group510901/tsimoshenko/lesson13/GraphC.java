package by.it.group510901.tsimoshenko.lesson13;

import java.util.*;

public class GraphC {

    static Map<String, TreeSet<String>> radj = new TreeMap<>();
    static Map<String, TreeSet<String>> adj = new TreeMap<>();

    static void dfs2(String v, Map<String, Integer> compOf, TreeSet<String> comp, int id) {
        compOf.put(v, id);
        comp.add(v);
        for (String u : radj.get(v)) {
            if (!compOf.containsKey(u)) dfs2(u, compOf, comp, id);
        }
    }

    private static void parseGraph(String line) {
        adj.clear();
        radj.clear();
        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] e = part.split("->");
            String from = e[0].trim();
            String to = e[1].trim();
            adj.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            adj.computeIfAbsent(to, k -> new TreeSet<>());
            radj.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            radj.computeIfAbsent(from, k -> new TreeSet<>());
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";
        parseGraph(line);

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String v : adj.keySet()) {
            if (!visited.contains(v)) dfs1(v, visited, order);
        }

        Map<String, Integer> compOf = new HashMap<>();
        List<TreeSet<String>> comps = new ArrayList<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (!compOf.containsKey(v)) {
                TreeSet<String> comp = new TreeSet<>();
                dfs2(v, compOf, comp, comps.size());
                comps.add(comp);
            }
        }

        int n = comps.size();
        List<Set<Integer>> cAdj = new ArrayList<>();
        for (int i = 0; i < n; i++) cAdj.add(new HashSet<>());
        int[] indeg = new int[n];
        for (Map.Entry<String, TreeSet<String>> en : adj.entrySet()) {
            int a = compOf.get(en.getKey());
            for (String to : en.getValue()) {
                int b = compOf.get(to);
                if (a != b && cAdj.get(a).add(b)) indeg[b]++;
            }
        }

        String[] names = new String[n];
        for (int i = 0; i < n; i++) names[i] = String.join("", comps.get(i));

        PriorityQueue<Integer> queue = new PriorityQueue<>(Comparator.comparing(i -> names[i]));
        for (int i = 0; i < n; i++) if (indeg[i] == 0) queue.add(i);

        StringBuilder sb = new StringBuilder();
        while (!queue.isEmpty()) {
            int c = queue.poll();
            sb.append(names[c]).append("\n");
            for (int d : cAdj.get(c)) {
                if (--indeg[d] == 0) queue.add(d);
            }
        }
        System.out.print(sb);
    }

    static void dfs1(String v, Set<String> visited, List<String> order) {
        visited.add(v);
        for (String u : adj.get(v)) {
            if (!visited.contains(u)) dfs1(u, visited, order);
        }
        order.add(v);
    }
}
