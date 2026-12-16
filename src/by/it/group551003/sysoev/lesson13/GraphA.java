package by.it.group551003.sysoev.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String[] edges = sc.nextLine().split(",");

        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Integer> degree = new TreeMap<>();

        for (String edge : edges) {
            String[] v = edge.trim().split("\\s*->\\s*");
            String from = v[0].trim();
            String to = v[1].trim();

            graph.putIfAbsent(from, new TreeSet<>());
            graph.putIfAbsent(to, new TreeSet<>());
            degree.putIfAbsent(from, 0);
            degree.putIfAbsent(to, 0);

            if (graph.get(from).add(to)) {
                degree.put(to, degree.get(to) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>();

        for (String v : degree.keySet()) {
            if (degree.get(v) == 0) {
                queue.add(v);
            }
        }

        List<String> result = new ArrayList<>();

        while (!queue.isEmpty()) {
            String v = queue.poll();
            result.add(v);

            for (String next : graph.get(v)) {
                degree.put(next, degree.get(next) - 1);
                if (degree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}