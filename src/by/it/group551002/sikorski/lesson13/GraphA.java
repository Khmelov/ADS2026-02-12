package by.it.group551002.sikorski.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Задание A: топологическая сортировка ориентированного графа (алгоритм Кана).
 */
public class GraphA {

    private static final Pattern EDGE = Pattern.compile("([^\\s,]+)\\s*->\\s*([^\\s,]+)");

    public static void main(String[] args) throws Exception {
        StringBuilder input = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                input.append(line).append('\n');
            }
        }

        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();
        Matcher matcher = EDGE.matcher(input);
        while (matcher.find()) {
            String from = matcher.group(1);
            String to = matcher.group(2);
            graph.computeIfAbsent(from, key -> new TreeSet<>());
            graph.computeIfAbsent(to, key -> new TreeSet<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);
            if (graph.get(from).add(to)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        StringBuilder out = new StringBuilder();
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            if (out.length() > 0) {
                out.append(' ');
            }
            out.append(vertex);
            for (String next : graph.get(vertex)) {
                int degree = inDegree.get(next) - 1;
                inDegree.put(next, degree);
                if (degree == 0) {
                    queue.add(next);
                }
            }
        }
        System.out.println(out);
    }
}
