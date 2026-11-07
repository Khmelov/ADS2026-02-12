package by.it.group551003.molchan.lesson13;

import java.util.ArrayDeque;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, Set<String>> next = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();
            next.putIfAbsent(from, new TreeSet<>());
            next.putIfAbsent(to, new TreeSet<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);
            if (next.get(from).add(to)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        Queue<String> ready = new ArrayDeque<>();
        for (String vertex : inDegree.keySet()) {
            if (inDegree.get(vertex) == 0) {
                ready.add(vertex);
            }
        }

        int removed = 0;
        while (!ready.isEmpty()) {
            String vertex = ready.poll();
            removed++;
            for (String neighbor : next.get(vertex)) {
                inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                if (inDegree.get(neighbor) == 0) {
                    ready.add(neighbor);
                }
            }
        }

        if (removed < inDegree.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}
