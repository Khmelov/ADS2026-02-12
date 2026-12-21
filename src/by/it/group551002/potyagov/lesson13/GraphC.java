package by.it.group551002.potyagov.lesson13;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {

    public static void main(String[] args) throws Exception {
        String line;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
            line = reader.readLine();
        }
        if (line == null || line.isBlank()) {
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
        Map<String, Integer> indexOf = new HashMap<>();
        List<String> vertices = adjacency.keySet().stream().toList();
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            indexOf.put(vertices.get(i), i);
        }
        int[][] graph = new int[n][];
        for (int i = 0; i < n; i++) {
            Set<String> targets = adjacency.get(vertices.get(i));
            int[] row = new int[targets.size()];
            int j = 0;
            for (String target : targets) {
                row[j++] = indexOf.get(target);
            }
            graph[i] = row;
        }

        int[] index = new int[n];
        int[] low = new int[n];
        boolean[] onStack = new boolean[n];
        Deque<Integer> stack = new ArrayDeque<>();
        java.util.Arrays.fill(index, -1);
        int counter = 0;
        List<List<Integer>> components = new java.util.ArrayList<>();

        for (int start = 0; start < n; start++) {
            if (index[start] != -1) {
                continue;
            }
            Deque<int[]> frames = new ArrayDeque<>();
            frames.push(new int[]{start, 0});
            index[start] = low[start] = counter++;
            stack.push(start);
            onStack[start] = true;
            while (!frames.isEmpty()) {
                int[] frame = frames.peek();
                int v = frame[0];
                int[] edges = graph[v];
                if (frame[1] < edges.length) {
                    int w = edges[frame[1]++];
                    if (index[w] == -1) {
                        index[w] = low[w] = counter++;
                        stack.push(w);
                        onStack[w] = true;
                        frames.push(new int[]{w, 0});
                    } else if (onStack[w]) {
                        low[v] = Math.min(low[v], index[w]);
                    }
                } else {
                    frames.pop();
                    if (low[v] == index[v]) {
                        List<Integer> component = new java.util.ArrayList<>();
                        int w;
                        do {
                            w = stack.pop();
                            onStack[w] = false;
                            component.add(w);
                        } while (w != v);
                        components.add(component);
                    }
                    if (!frames.isEmpty()) {
                        int parent = frames.peek()[0];
                        low[parent] = Math.min(low[parent], low[v]);
                    }
                }
            }
        }

        java.util.Collections.reverse(components);
        StringBuilder out = new StringBuilder();
        boolean first = true;
        for (List<Integer> component : components) {
            List<String> names = new java.util.ArrayList<>();
            for (int v : component) {
                names.add(vertices.get(v));
            }
            java.util.Collections.sort(names);
            if (!first) {
                out.append('\n');
            }
            first = false;
            for (String name : names) {
                out.append(name);
            }
        }
        System.out.println(out);
    }
}
