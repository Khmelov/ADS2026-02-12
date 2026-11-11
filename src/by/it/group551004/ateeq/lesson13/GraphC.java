package by.it.group551004.ateeq.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                Map<String, Set<String>> graph = new HashMap<>();
                Map<String, Set<String>> transposed = new HashMap<>();
                Set<String> allVertices = new TreeSet<>();

                String[] edges = line.split(",");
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

                Set<String> visited = new HashSet<>();
                List<String> order = new ArrayList<>();
                for (String v : allVertices) {
                    if (!visited.contains(v)) {
                        dfs1(v, graph, visited, order);
                    }
                }

                Set<String> visited2 = new HashSet<>();
                List<Set<String>> sccList = new ArrayList<>();
                Map<String, Integer> vertexToScc = new HashMap<>();

                for (int i = order.size() - 1; i >= 0; i--) {
                    String v = order.get(i);
                    if (!visited2.contains(v)) {
                        Set<String> scc = new TreeSet<>();
                        dfs2(v, transposed, visited2, scc);
                        int sccId = sccList.size();
                        sccList.add(scc);
                        for (String node : scc) {
                            vertexToScc.put(node, sccId);
                        }
                    }
                }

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

                List<String> sccStrings = new ArrayList<>();
                for (int i = 0; i < sccList.size(); i++) {
                    Set<String> scc = sccList.get(i);
                    StringBuilder sb = new StringBuilder();
                    for (String s : scc) {
                        sb.append(s);
                    }
                    sccStrings.add(sb.toString());
                }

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
    }

    private static void dfs1(String u, Map<String, Set<String>> graph, Set<String> visited, List<String> order) {
        visited.add(u);
        Set<String> neighbors = graph.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (!visited.contains(v)) {
                    dfs1(v, graph, visited, order);
                }
            }
        }
        order.add(u);
    }

    private static void dfs2(String u, Map<String, Set<String>> transposed, Set<String> visited, Set<String> scc) {
        visited.add(u);
        scc.add(u);
        Set<String> neighbors = transposed.get(u);
        if (neighbors != null) {
            for (String v : neighbors) {
                if (!visited.contains(v)) {
                    dfs2(v, transposed, visited, scc);
                }
            }
        }
    }
}
