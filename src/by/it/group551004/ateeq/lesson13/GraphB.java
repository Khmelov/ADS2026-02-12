package by.it.group551004.ateeq.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                Map<String, Set<String>> graph = new HashMap<>();
                Map<String, Integer> inDegree = new HashMap<>();

                String[] edges = line.split(",");
                for (int i = 0; i < edges.length; i++) {
                    String edge = edges[i].trim();
                    int arrow = edge.indexOf("->");
                    if (arrow != -1) {
                        String u = edge.substring(0, arrow).trim();
                        String v = edge.substring(arrow + 2).trim();
                        if (!u.isEmpty() && !v.isEmpty()) {
                            if (!graph.containsKey(u)) {
                                graph.put(u, new HashSet<>());
                            }
                            if (!graph.containsKey(v)) {
                                graph.put(v, new HashSet<>());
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

                ArrayDeque<String> queue = new ArrayDeque<>();
                for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
                    if (entry.getValue() == 0) {
                        queue.offer(entry.getKey());
                    }
                }

                int processedCount = 0;
                while (!queue.isEmpty()) {
                    String curr = queue.poll();
                    processedCount++;

                    Set<String> neighbors = graph.get(curr);
                    if (neighbors != null) {
                        for (String next : neighbors) {
                            int deg = inDegree.get(next) - 1;
                            inDegree.put(next, deg);
                            if (deg == 0) {
                                queue.offer(next);
                            }
                        }
                    }
                }

                if (processedCount < inDegree.size()) {
                    System.out.println("yes");
                } else {
                    System.out.println("no");
                }
            }
        }
    }
}
