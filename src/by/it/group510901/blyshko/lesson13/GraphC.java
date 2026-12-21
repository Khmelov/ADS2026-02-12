package by.it.group510901.blyshko.lesson13;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {
    private static class Frame {
        final String vertex;
        final Iterator<String> neighbors;

        Frame(String vertex, Map<String, Set<String>> edges) {
            this.vertex = vertex;
            neighbors = edges.get(vertex).iterator();
        }
    }

    // Iterative DFS keeps long chains off the Java call stack.
    private static void finishOrder(String start, Map<String, Set<String>> edges,
                                    Set<String> visited, List<String> order) {
        Deque<Frame> stack = new ArrayDeque<>();
        visited.add(start);
        stack.push(new Frame(start, edges));
        while (!stack.isEmpty()) {
            Frame frame = stack.peek();
            if (frame.neighbors.hasNext()) {
                String neighbor = frame.neighbors.next();
                if (visited.add(neighbor)) stack.push(new Frame(neighbor, edges));
            } else {
                order.add(frame.vertex);
                stack.pop();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        DirectedGraph graph = DirectedGraph.read();
        Map<String, Set<String>> reversed = new TreeMap<>();
        for (String vertex : graph.edges.keySet()) reversed.put(vertex, new TreeSet<>());
        for (var entry : graph.edges.entrySet()) {
            for (String neighbor : entry.getValue()) reversed.get(neighbor).add(entry.getKey());
        }
        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String vertex : graph.edges.keySet()) {
            if (!visited.contains(vertex)) finishOrder(vertex, graph.edges, visited, order);
        }
        visited.clear();
        StringBuilder result = new StringBuilder();
        for (int i = order.size() - 1; i >= 0; i--) {
            String vertex = order.get(i);
            if (!visited.add(vertex)) continue;
            Set<String> component = new TreeSet<>();
            Deque<String> stack = new ArrayDeque<>();
            stack.push(vertex);
            while (!stack.isEmpty()) {
                String current = stack.pop();
                component.add(current);
                for (String neighbor : reversed.get(current)) {
                    if (visited.add(neighbor)) stack.push(neighbor);
                }
            }
            if (result.length() > 0) result.append('\n');
            for (String member : component) result.append(member);
        }
        System.out.println(result);
    }
}
