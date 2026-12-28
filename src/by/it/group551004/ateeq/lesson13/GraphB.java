package by.it.group551004.ateeq.lesson13;

import java.util.*;

public class GraphB {

    // Vertex colors for graph cycle detection
    private static final int WHITE = 0; // Unvisited
    private static final int GRAY = 1;  // Visiting (in current recursion path)
    private static final int BLACK = 2; // Visited (fully processed)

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
            Map<String, Integer> colors = new HashMap<>();

            String[] edges = input.split(",");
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
                        graph.get(u).add(v);

                        if (!colors.containsKey(u)) {
                            colors.put(u, WHITE);
                        }
                        if (!colors.containsKey(v)) {
                            colors.put(v, WHITE);
                        }
                    }
                }
            }

            boolean isCycleDetected = false;
            Iterator<String> nodeIter = colors.keySet().iterator();
            while (!isCycleDetected && nodeIter.hasNext()) {
                String node = nodeIter.next();
                if (colors.get(node) == WHITE) {
                    if (hasCycleDfs(node, graph, colors)) {
                        isCycleDetected = true;
                    }
                }
            }

            if (isCycleDetected) {
                System.out.println("yes");
            } else {
                System.out.println("no");
            }
        } else {
            System.out.println("no");
        }
    }

    private static boolean hasCycleDfs(String u, Map<String, Set<String>> graph, Map<String, Integer> colors) {
        colors.put(u, GRAY); // Mark as currently visiting
        boolean isCycleFound = false;

        Set<String> neighbors = graph.get(u);
        if (neighbors != null) {
            Iterator<String> iter = neighbors.iterator();
            while (!isCycleFound && iter.hasNext()) {
                String v = iter.next();
                int color = colors.getOrDefault(v, WHITE);
                if (color == GRAY) {
                    isCycleFound = true; // Found a back-edge to an active ancestor!
                } else if (color == WHITE) {
                    if (hasCycleDfs(v, graph, colors)) {
                        isCycleFound = true;
                    }
                }
            }
        }

        colors.put(u, BLACK); // Mark as fully visited
        return isCycleFound;
    }
}
