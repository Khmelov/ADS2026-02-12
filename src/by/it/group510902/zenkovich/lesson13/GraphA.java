package by.it.group510902.zenkovich.lesson13;


import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();

        Map<String, Set<String>> graph = new HashMap<>();
        Set<String> allVertices = new HashSet<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                String from = parts[0].trim();
                String to = parts[1].trim();

                allVertices.add(from);
                allVertices.add(to);
                graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
                graph.computeIfAbsent(to, k -> new TreeSet<>());
            }
        }

        Map<String, Integer> inDegree = new HashMap<>();
        for (String v : allVertices) {
            inDegree.put(v, 0);
        }
        for (Map.Entry<String, Set<String>> entry : graph.entrySet()) {
            for (String neighbor : entry.getValue()) {
                inDegree.put(neighbor, inDegree.get(neighbor) + 1);
            }
        }

        PriorityQueue<String> pq = new PriorityQueue<>();
        for (String v : allVertices) {
            if (inDegree.get(v) == 0) {
                pq.add(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!pq.isEmpty()) {
            String current = pq.poll();
            result.add(current);

            for (String neighbor : graph.getOrDefault(current, Collections.emptySet())) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    pq.add(neighbor);
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}
