package by.it.group551004.ateeq.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StringBuilder sb = new StringBuilder();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(line);
            }
        }

        String input = sb.toString();
        if (!input.isEmpty()) {
            Map<String, Set<String>> graph = new HashMap<>();
            Map<String, Integer> inDegree = new HashMap<>();

            String[] edges = input.split(",");
            for (int i = 0; i < edges.length; i++) {
                String edge = edges[i].trim();
                int arrow = edge.indexOf("->");
                if (arrow != -1) {
                    String u = edge.substring(0, arrow).trim();
                    String v = edge.substring(arrow + 2).trim();
                    if (!u.isEmpty() && !v.isEmpty()) {
                        if (!graph.containsKey(u)) {
                            graph.put(u, new TreeSet<>());
                        }
                        if (!graph.containsKey(v)) {
                            graph.put(v, new TreeSet<>());
                        }
                        if (!inDegree.containsKey(u)) {
                            inDegree.put(u, 0);
                        }
                        if (!inDegree.containsKey(v)) {
                            inDegree.put(v, 0);
                        }
                        if (graph.get(u).add(v)) {
                            inDegree.put(v, inDegree.get(v) + 1);
                        }
                    }
                }
            }

            PriorityQueue<String> pq = new PriorityQueue<>();
            for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
                if (entry.getValue() == 0) {
                    pq.offer(entry.getKey());
                }
            }

            StringBuilder result = new StringBuilder();
            boolean isFirst = true;
            while (!pq.isEmpty()) {
                String curr = pq.poll();
                if (!isFirst) {
                    result.append(" ");
                }
                result.append(curr);
                isFirst = false;

                Set<String> neighbors = graph.get(curr);
                if (neighbors != null) {
                    for (String next : neighbors) {
                        int deg = inDegree.get(next) - 1;
                        inDegree.put(next, deg);
                        if (deg == 0) {
                            pq.offer(next);
                        }
                    }
                }
            }

            System.out.println(result.toString());
        }
    }
}
