package by.it.group551004.karpovich.lesson13;

import java.util.*;

public class GraphC {

    private static Map<String, Set<String>> graph = new TreeMap<>();
    private static Map<String, Set<String>> reversed = new TreeMap<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine() : "";

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] ft = part.split("->");
            String from = ft[0].trim();
            String to = ft[1].trim();
            graph.putIfAbsent(from, new TreeSet<>());
            graph.putIfAbsent(to, new TreeSet<>());
            reversed.putIfAbsent(from, new TreeSet<>());
            reversed.putIfAbsent(to, new TreeSet<>());
            graph.get(from).add(to);
            reversed.get(to).add(from);
        }

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String v : graph.keySet()) {
            if (!visited.contains(v)) dfs1(v, visited, order);
        }

        Map<String, Integer> compOf = new HashMap<>();
        List<TreeSet<String>> comps = new ArrayList<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            String v = order.get(i);
            if (!compOf.containsKey(v)) {
                TreeSet<String> comp = new TreeSet<>();
                dfs2(v, comp, compOf, comps.size());
                comps.add(comp);
            }
        }

        int n = comps.size();
        List<Set<Integer>> dag = new ArrayList<>();
        int[] inDegree = new int[n];
        for (int i = 0; i < n; i++) dag.add(new HashSet<>());
        for (String u : graph.keySet()) {
            for (String v : graph.get(u)) {
                int cu = compOf.get(u);
                int cv = compOf.get(v);
                if (cu != cv && dag.get(cu).add(cv)) {
                    inDegree[cv]++;
                }
            }
        }

        String[] names = new String[n];
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder();
            for (String s : comps.get(i)) sb.append(s);
            names[i] = sb.toString();
        }

        PriorityQueue<Integer> queue = new PriorityQueue<>(
                (a, b) -> names[a].compareTo(names[b]));
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) queue.add(i);
        }

        StringBuilder result = new StringBuilder();
        while (!queue.isEmpty()) {
            int c = queue.poll();
            result.append(names[c]).append('\n');
            for (int next : dag.get(c)) {
                if (--inDegree[next] == 0) queue.add(next);
            }
        }
        System.out.print(result);
    }

    private static void dfs1(String v, Set<String> visited, List<String> order) {
        visited.add(v);
        for (String next : graph.get(v)) {
            if (!visited.contains(next)) dfs1(next, visited, order);
        }
        order.add(v);
    }

    private static void dfs2(String v, TreeSet<String> comp,
                             Map<String, Integer> compOf, int id) {
        compOf.put(v, id);
        comp.add(v);
        for (String next : reversed.get(v)) {
            if (!compOf.containsKey(next)) dfs2(next, comp, compOf, id);
        }
    }
}