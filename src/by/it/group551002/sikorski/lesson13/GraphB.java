package by.it.group551002.sikorski.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GraphB {

    private static final Pattern EDGE = Pattern.compile("([^\\s,]+)\\s*->\\s*([^\\s,]+)");

    public static void main(String[] args) throws Exception {
        StringBuilder input = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = reader.readLine()) != null) {
                input.append(line).append('\n');
            }
        }

        Map<String, Set<String>> graph = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Matcher matcher = EDGE.matcher(input);
        while (matcher.find()) {
            String from = matcher.group(1);
            String to = matcher.group(2);
            graph.computeIfAbsent(from, key -> new HashSet<>());
            graph.computeIfAbsent(to, key -> new HashSet<>());
            inDegree.putIfAbsent(from, 0);
            inDegree.putIfAbsent(to, 0);
            if (graph.get(from).add(to)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        Queue<String> queue = new ArrayDeque<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        int visited = 0;
        while (!queue.isEmpty()) {
            String vertex = queue.poll();
            visited++;
            for (String next : graph.get(vertex)) {
                int degree = inDegree.get(next) - 1;
                inDegree.put(next, degree);
                if (degree == 0) {
                    queue.add(next);
                }
            }
        }

        System.out.println(visited == inDegree.size() ? "no" : "yes");
    }
}
