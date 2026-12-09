package by.it.group551003.kovalchuk.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String input = sc.nextLine();

        Map<String, List<String>> graph = new TreeMap<>();
        Set<String> vertices = new TreeSet<>();

        String[] edges = input.split(", ");

        for (String edge : edges) {
            String[] parts = edge.split(" -> ");
            String from = parts[0];
            String to = parts[1];

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);

            vertices.add(from);
            vertices.add(to);
        }

        Map<String, Integer> indegree = new HashMap<>();
        for (String v : vertices) {
            indegree.put(v, 0);
        }

        for (String v : graph.keySet()) {
            for (String to : graph.get(v)) {
                indegree.put(to, indegree.get(to) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>();

        for (String v : vertices) {
            if (indegree.get(v) == 0) {
                queue.add(v);
            }
        }

        while (!queue.isEmpty()) {
            String v = queue.poll();
            System.out.print(v + " ");

            for (String to : graph.get(v)) {
                indegree.put(to, indegree.get(to) - 1);

                if (indegree.get(to) == 0) {
                    queue.add(to);
                }
            }
        }
    }
}