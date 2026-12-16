package by.it.group551003.sologub.lesson13;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        scanner.close();

        if (input.isEmpty()) {
            System.out.println();
            return;
        }

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        String[] edges = input.split(",");
        for (String rawEdge : edges) {
            String edge = rawEdge.trim();
            if (edge.isEmpty()) {
                continue;
            }
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();

            adj.putIfAbsent(from, new TreeSet<>());
            adj.putIfAbsent(to, new TreeSet<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);

            if (adj.get(from).add(to)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        PriorityQueue<String> readyQueue = new PriorityQueue<>(Comparator.naturalOrder());
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                readyQueue.offer(entry.getKey());
            }
        }

        List<String> order = new ArrayList<>();
        while (!readyQueue.isEmpty()) {
            String current = readyQueue.poll();
            order.add(current);

            for (String next : adj.getOrDefault(current, Set.of())) {
                int updatedDegree = inDegree.get(next) - 1;
                inDegree.put(next, updatedDegree);
                if (updatedDegree == 0) {
                    readyQueue.offer(next);
                }
            }
        }

        System.out.println(String.join(" ", order));
    }
}