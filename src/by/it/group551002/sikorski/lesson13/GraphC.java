package by.it.group551002.sikorski.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GraphC {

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
        Map<String, Set<String>> reversed = new TreeMap<>();
        Matcher matcher = EDGE.matcher(input);
        while (matcher.find()) {
            String from = matcher.group(1);
            String to = matcher.group(2);
            graph.computeIfAbsent(from, key -> new TreeSet<>()).add(to);
            reversed.computeIfAbsent(to, key -> new TreeSet<>()).add(from);
            graph.computeIfAbsent(to, key -> new TreeSet<>());
            reversed.computeIfAbsent(from, key -> new TreeSet<>());
        }

        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs(vertex, graph, visited, order);
            }
        }

        Set<String> used = new HashSet<>();
        List<List<String>> components = new ArrayList<>();
        Map<String, Integer> componentOf = new HashMap<>();
        for (int i = order.size() - 1; i >= 0; i--) {
            String vertex = order.get(i);
            if (!used.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfs(vertex, reversed, used, component);
                Collections.sort(component);
                int id = components.size();
                components.add(component);
                for (String member : component) {
                    componentOf.put(member, id);
                }
            }
        }

        int count = components.size();
        Set<Integer>[] links = new Set[count];
        int[] inDegree = new int[count];
        String[] keys = new String[count];
        for (int i = 0; i < count; i++) {
            links[i] = new TreeSet<>();
            keys[i] = String.join("", components.get(i));
        }
        for (String from : graph.keySet()) {
            for (String to : graph.get(from)) {
                int source = componentOf.get(from);
                int target = componentOf.get(to);
                if (source != target && links[source].add(target)) {
                    inDegree[target]++;
                }
            }
        }

        // Черга компонент сортується за їхнім рядком-ключем (лексикографічно).
        PriorityQueue<Integer> queue = new PriorityQueue<>((a, b) -> {
            int cmp = keys[a].compareTo(keys[b]);
            return cmp != 0 ? cmp : Integer.compare(a, b);
        });
        for (int i = 0; i < count; i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
            }
        }

        StringBuilder out = new StringBuilder();
        int processed = 0;
        while (!queue.isEmpty()) {
            int id = queue.poll();
            if (out.length() > 0) {
                out.append('\n');
            }
            out.append(keys[id]);
            processed++;
            for (int next : links[id]) {
                int degree = inDegree[next] - 1;
                inDegree[next] = degree;
                if (degree == 0) {
                    queue.add(next);
                }
            }
        }
        if (processed < count) {
            List<String> rest = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                if (inDegree[i] > 0) {
                    rest.add(keys[i]);
                }
            }
            Collections.sort(rest);
            for (String key : rest) {
                if (out.length() > 0) {
                    out.append('\n');
                }
                out.append(key);
            }
        }
        System.out.println(out);
    }

    private static void dfs(String vertex, Map<String, Set<String>> graph, Set<String> visited, List<String> result) {
        visited.add(vertex);
        for (String next : graph.getOrDefault(vertex, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfs(next, graph, visited, result);
            }
        }
        result.add(vertex);
    }
}
