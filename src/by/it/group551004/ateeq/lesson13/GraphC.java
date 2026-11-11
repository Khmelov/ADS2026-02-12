package by.it.group551004.ateeq.lesson13;

import java.util.*;

public class GraphC {

    // Vertex colors for graph DFS traversals
    private static final int WHITE = 0; // Unvisited
    private static final int GRAY = 1;  // In process
    private static final int BLACK = 2; // Visited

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
            Map<String, Set<String>> transposed = new HashMap<>();
            Set<String> allVertices = new TreeSet<>();

            String[] edges = input.split(",");
            for (int i = 0; i < edges.length; i++) {
                String edge = edges[i].trim();
                int arrow = edge.indexOf("->");
                if (arrow != -1) {
                    String u = edge.substring(0, arrow).trim();
                    String v = edge.substring(arrow + 2).trim();
                    if (!u.isEmpty() && !v.isEmpty()) {
                        allVertices.add(u);
                        allVertices.add(v);
                        if (!graph.containsKey(u)) {
                            graph.put(u, new HashSet<>());
                        }
                        if (!graph.containsKey(v)) {
                            graph.put(v, new HashSet<>());
                        }
                        graph.get(u).add(v);

                        if (!transposed.containsKey(u)) {
                            transposed.put(u, new HashSet<>());
                        }
                        if (!transposed.containsKey(v)) {
                            transposed.put(v, new HashSet<>());
                        }
                        transposed.get(v).add(u);
                    }
                }
            }

            // Step 1: DFS post-order finishing times using vertex colors
            Map<String, Integer> colors = new HashMap<>();
            for (String v : allVertices) {
                colors.put(v, WHITE);
            }

            List<String> order = new ArrayList<>();
            for (String v : allVertices) {
                if (colors.get(v) == WHITE) {
                    dfs1(v, graph, colors, order);
                }
            }

            // Step 2: DFS on transposed graph in reverse finishing order using vertex colors
            Map<String, Integer> revColors = new HashMap<>();
            for (String v : allVertices) {
                revColors.put(v, WHITE);
            }

            List<Set<String>> sccList = new ArrayList<>();
            Map<String, Integer> vertexToScc = new HashMap<>();

            for (int i = order.size() - 1; i >= 0; i--) {
                String v = order.get(i);
                if (revColors.get(v) == WHITE) {
                    Set<String> scc = new TreeSet<>();
                    dfs2(v, transposed, revColors, scc);
                    int sccId = sccList.size();
                    sccList.add(scc);
                    for (String node : scc) {
                        vertexToScc.put(node, sccId);
                    }
                }
            }

            // Step 3: Build condensation DAG of SCC components
            int k = sccList.size();
            Map<Integer, Set<Integer>> dag = new HashMap<>();
            int[] inDegree = new int[k];
            for (int i = 0; i < k; i++) {
                dag.put(i, new HashSet<>());
            }

            for (String u : allVertices) {
                int uScc = vertexToScc.get(u);
                Set<String> neighbors = graph.get(u);
                if (neighbors != null) {
                    for (String v : neighbors) {
                        int vScc = vertexToScc.get(v);
                        if (uScc != vScc) {
                            if (dag.get(uScc).add(vScc)) {
                                inDegree[vScc]++;
                            }
                        }
                    }
                }
            }

            // Step 4: Lexicographical names for each SCC
            List<String> sccStrings = new ArrayList<>();
            for (int i = 0; i < sccList.size(); i++) {
                Set<String> scc = sccList.get(i);
                StringBuilder componentBuilder = new StringBuilder();
                for (String s : scc) {
                    componentBuilder.append(s);
                }
                sccStrings.add(componentBuilder.toString());
            }

            // Step 5: Kahn's topological sort on DAG from source to sink with alphabetical tie-breaking
            PriorityQueue<Integer> pq = new PriorityQueue<>(new Comparator<Integer>() {
                @Override
                public int compare(Integer o1, Integer o2) {
                    return sccStrings.get(o1).compareTo(sccStrings.get(o2));
                }
            });

            for (int i = 0; i < k; i++) {
                if (inDegree[i] == 0) {
                    pq.offer(i);
                }
            }

            while (!pq.isEmpty()) {
                int curr = pq.poll();
                System.out.println(sccStrings.get(curr));
                Set<Integer> nextNodes = dag.get(curr);
                if (nextNodes != null) {
                    for (int next : nextNodes) {
                        inDegree[next]--;
                        if (inDegree[next] == 0) {
                            pq.offer(next);
                        }
                    }
                }
            }
        }
    }

    private static void dfs1(String u, Map<String, Set<String>> graph, Map<String, Integer> colors, List<String> order) {
        colors.put(u, GRAY);
        Set<String> neighbors = graph.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (colors.getOrDefault(v, WHITE) == WHITE) {
                    dfs1(v, graph, colors, order);
                }
            }
        }
        colors.put(u, BLACK);
        order.add(u);
    }

    private static void dfs2(String u, Map<String, Set<String>> transposed, Map<String, Integer> revColors, Set<String> scc) {
        revColors.put(u, GRAY);
        scc.add(u);
        Set<String> neighbors = transposed.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (revColors.getOrDefault(v, WHITE) == WHITE) {
                    dfs2(v, transposed, revColors, scc);
                }
            }
        }
        revColors.put(u, BLACK);
    }
}
