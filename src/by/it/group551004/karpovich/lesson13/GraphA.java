package by.it.group551004.karpovich.lesson13;

import java.util.*;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.hasNextLine() ? scanner.nextLine() : "";

        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] ft = part.split("->");
            String from = ft[0].trim();
            String to = ft[1].trim();
            graph.putIfAbsent(from, new TreeSet<>());
            graph.putIfAbsent(to, new TreeSet<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);
            if (graph.get(from).add(to)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) queue.add(e.getKey());
        }

        StringBuilder sb = new StringBuilder();
        while (!queue.isEmpty()) {
            String v = queue.poll();
            if (sb.length() > 0) sb.append(' ');
            sb.append(v);
            for (String next : graph.get(v)) {
                int d = inDegree.get(next) - 1;
                inDegree.put(next, d);
                if (d == 0) queue.add(next);
            }
        }
        System.out.println(sb);
    }
}