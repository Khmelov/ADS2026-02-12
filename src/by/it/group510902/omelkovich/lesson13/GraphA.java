package by.it.group510902.omelkovich.lesson13;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.TreeMap;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, List<String>> edges = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        for (String part : line.split(",")) {
            String[] ab = part.split("->");
            String from = ab[0].trim();
            String to = ab[1].trim();

            edges.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            edges.computeIfAbsent(to, k -> new ArrayList<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.merge(to, 1, Integer::sum);
        }

        PriorityQueue<String> ready = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) ready.add(e.getKey());
        }

        StringBuilder result = new StringBuilder();
        while (!ready.isEmpty()) {
            String v = ready.poll();
            result.append(v).append(' ');
            for (String next : edges.get(v)) {
                int d = inDegree.get(next) - 1;
                inDegree.put(next, d);
                if (d == 0) ready.add(next);
            }
        }
        System.out.println(result.toString().trim());
    }
}
