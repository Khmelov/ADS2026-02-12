package by.it.group510901.tsimoshenko.lesson13;

import java.util.*;

public class GraphA {

    private static List<String> topologicalSort(Map<String, TreeSet<String>> adj,
                                                Map<String, Integer> indeg) {
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> en : indeg.entrySet()) {
            if (en.getValue() == 0) queue.add(en.getKey());
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String v = queue.poll();
            result.add(v);
            for (String u : adj.get(v)) {
                if (indeg.merge(u, -1, Integer::sum) == 0) {
                    queue.add(u);
                }
            }
        }
        return result;
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";

        Map<String, TreeSet<String>> adj = new TreeMap<>();
        Map<String, Integer> indeg = new TreeMap<>();
        parseEdges(line, adj, indeg);

        List<String> result = topologicalSort(adj, indeg);
        if (result.size() != adj.size()) {
            System.out.println("Граф содержит цикл, топологическая сортировка невозможна");
        } else {
            System.out.println(String.join(" ", result));
        }
    }

    private static void parseEdges(String line,
                                   Map<String, TreeSet<String>> adj,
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

            adj.computeIfAbsent(from, k -> new TreeSet<>());
            adj.computeIfAbsent(to, k -> new TreeSet<>());
            indeg.putIfAbsent(from, 0);
            indeg.putIfAbsent(to, 0);

            if (adj.get(from).add(to)) {
                indeg.merge(to, 1, Integer::sum);
            }
        }
    }
}
