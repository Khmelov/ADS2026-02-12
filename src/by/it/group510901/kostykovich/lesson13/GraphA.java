package by.it.group510901.kostykovich.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, Integer> degree = new HashMap<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] nodes = edge.trim().split("->");
            if (nodes.length < 2) {
                continue;
            }
            String from = nodes[0].trim();
            String to = nodes[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            degree.putIfAbsent(from, 0);
            degree.putIfAbsent(to, 0);

            graph.get(from).add(to);
            degree.put(to, degree.get(to) + 1);
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : degree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);

            for (String neighbor : graph.get(current)) {
                int newDegree = degree.get(neighbor) - 1;
                degree.put(neighbor, newDegree);
                if (newDegree == 0) {
                    queue.add(neighbor);
                }
            }
        }

        System.out.println(String.join(" ", result));
    }
}
