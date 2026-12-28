package by.it.group551002.potyagov.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphB {

    public static void main(String[] args) throws Exception {
        String line;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            line = reader.readLine();
        }
        if (line == null || line.isBlank()) {
            System.out.println("no");
            return;
        }
        Map<String, Set<String>> adjacency = new TreeMap<>();
        for (String part : line.split(",")) {
            String[] halves = part.split("->");
            if (halves.length != 2) {
                continue;
            }
            String from = halves[0].trim();
            String to = halves[1].trim();
            adjacency.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            adjacency.putIfAbsent(to, new TreeSet<>());
        }
        Map<String, Integer> color = new HashMap<>();
        for (String vertex : adjacency.keySet()) {
            color.put(vertex, 0);
        }
        boolean hasCycle = false;
        for (String vertex : adjacency.keySet()) {
            if (color.get(vertex) != 0) {
                continue;
            }
            Deque<Entry> stack = new ArrayDeque<>();
            color.put(vertex, 1);
            stack.push(new Entry(vertex, adjacency.get(vertex).iterator()));
            while (!stack.isEmpty() && !hasCycle) {
                Entry top = stack.peek();
                if (top.iterator.hasNext()) {
                    String next = top.iterator.next();
                    int state = color.get(next);
                    if (state == 1) {
                        hasCycle = true;
                        break;
                    }
                    if (state == 0) {
                        color.put(next, 1);
                        stack.push(new Entry(next, adjacency.get(next).iterator()));
                    }
                } else {
                    color.put(top.vertex, 2);
                    stack.pop();
                }
            }
            if (hasCycle) {
                break;
            }
        }
        System.out.println(hasCycle ? "yes" : "no");
    }

    private static final class Entry {
        final String vertex;
        final java.util.Iterator<String> iterator;

        Entry(String vertex, java.util.Iterator<String> iterator) {
            this.vertex = vertex;
            this.iterator = iterator;
        }
    }
}
