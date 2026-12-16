package by.it.group551003.sysoev.lesson13;

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String[] edges = sc.nextLine().split(",");

        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Integer> degree = new HashMap<>();

        for (String edge : edges) {
            String[] v = edge.trim().split("\\s*->\\s*");
            String from = v[0].trim();
            String to = v[1].trim();

            graph.putIfAbsent(from, new HashSet<>());
            graph.putIfAbsent(to, new HashSet<>());
            degree.putIfAbsent(from, 0);
            degree.putIfAbsent(to, 0);

            if (graph.get(from).add(to)) {
                degree.put(to, degree.get(to) + 1);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (String v : degree.keySet()) {
            if (degree.get(v) == 0) {
                queue.add(v);
            }
        }

        int count = 0;

        while (!queue.isEmpty()) {
            String v = queue.poll();
            count++;

            for (String next : graph.get(v)) {
                degree.put(next, degree.get(next) - 1);
                if (degree.get(next) == 0) {
                    queue.add(next);
                }
            }
        }

        System.out.println(count == degree.size() ? "no" : "yes");
    }
}