package by.it.group510901.gulchenko.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine().trim();

        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        if (input.isEmpty()) {
            System.out.println("no");
            return;
        }

        for (String edge : input.split(",")) {
            String[] vertices = edge.split("->");
            String from = vertices[0].trim();
            String to = vertices[1].trim();

            graph.putIfAbsent(from, new HashSet<>());
            graph.putIfAbsent(to, new HashSet<>());

            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);

            if (graph.get(from).add(to)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        Queue<String> ready = new ArrayDeque<>();

        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                ready.offer(vertex);
            }
        }

        int processed = 0;

        while (!ready.isEmpty()) {
            String vertex = ready.poll();
            processed++;

            for (String next : graph.get(vertex)) {
                int degree = inDegree.get(next) - 1;
                inDegree.put(next, degree);

                if (degree == 0) {
                    ready.offer(next);
                }
            }
        }

        System.out.println(processed == graph.size() ? "no" : "yes");
    }
}