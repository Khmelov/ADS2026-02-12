package by.it.group510901.tsimoshenko.lesson13;

import java.util.*;

public class GraphB {

    private static void readGraph(String line,
                                  Map<String, Set<String>> adj,
                                  Map<String, Integer> indeg) {
        if (line.isEmpty()) {
            return;
        }
        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;

            String[] e = part.split("->");
            String from = e[0].trim();
            String to = e[1].trim();

            adj.computeIfAbsent(from, k -> new HashSet<>());
            adj.computeIfAbsent(to, k -> new HashSet<>());
            indeg.putIfAbsent(from, 0);
            indeg.putIfAbsent(to, 0);

            if (adj.get(from).add(to)) {
                indeg.merge(to, 1, Integer::sum);
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Integer> indeg = new HashMap<>();
        readGraph(line, adj, indeg);

        System.out.println(hasCycle(adj, indeg) ? "yes" : "no");
    }

    private static boolean hasCycle(Map<String, Set<String>> adj,
                                    Map<String, Integer> indeg) {
        Deque<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> en : indeg.entrySet()) {
            if (en.getValue() == 0) queue.add(en.getKey());
        }

        int processed = 0;
        while (!queue.isEmpty()) {
            String v = queue.poll();
            processed++;
            for (String u : adj.get(v)) {
                if (indeg.merge(u, -1, Integer::sum) == 0) {
                    queue.add(u);
                }
            }
        }
        return processed != adj.size();
    }
}
