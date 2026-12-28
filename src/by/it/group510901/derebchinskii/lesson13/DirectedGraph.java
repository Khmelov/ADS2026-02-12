package by.it.group510901.derebchinskii.lesson13;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

final class DirectedGraph {
    private final Map<String, Set<String>> outgoing = new TreeMap<>();

    static DirectedGraph read() {
        Scanner input = new Scanner(System.in);
        DirectedGraph graph = new DirectedGraph();
        if (!input.hasNextLine()) return graph;
        for (String part : input.nextLine().split(",")) {
            String edge = part.trim();
            if (edge.isEmpty()) continue;
            int arrow = edge.indexOf("->");
            if (arrow < 0) {
                graph.addVertex(edge);
            } else {
                graph.addEdge(edge.substring(0, arrow).trim(), edge.substring(arrow + 2).trim());
            }
        }
        return graph;
    }

    private Set<String> addVertex(String vertex) {
        return outgoing.computeIfAbsent(vertex, ignored -> new TreeSet<>());
    }

    private void addEdge(String from, String to) {
        addVertex(from).add(to);
        addVertex(to);
    }

    List<String> topologicalOrder() {
        Map<String, Integer> indegree = new HashMap<>();
        for (String vertex : outgoing.keySet()) indegree.put(vertex, 0);
        for (Set<String> neighbors : outgoing.values()) {
            for (String neighbor : neighbors) indegree.merge(neighbor, 1, Integer::sum);
        }
        PriorityQueue<String> pending = new PriorityQueue<>();
        indegree.forEach((vertex, degree) -> {
            if (degree == 0) pending.add(vertex);
        });

        List<String> order = new ArrayList<>();
        while (!pending.isEmpty()) {
            String vertex = pending.remove();
            order.add(vertex);
            for (String neighbor : outgoing.get(vertex)) {
                if (indegree.merge(neighbor, -1, Integer::sum) == 0) pending.add(neighbor);
            }
        }
        return order;
    }

    boolean hasCycle() { return topologicalOrder().size() != outgoing.size(); }

    List<String> strongComponents() {
        DirectedGraph reverse = new DirectedGraph();
        for (var entry : outgoing.entrySet()) {
            reverse.addVertex(entry.getKey());
            for (String target : entry.getValue()) reverse.addEdge(target, entry.getKey());
        }

        List<String> finished = finishingOrder();
        List<String> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (int i = finished.size() - 1; i >= 0; i--) {
            String start = finished.get(i);
            if (!visited.add(start)) continue;
            Set<String> component = new TreeSet<>();
            Deque<String> pending = new ArrayDeque<>();
            pending.push(start);
            while (!pending.isEmpty()) {
                String vertex = pending.pop();
                component.add(vertex);
                for (String next : reverse.outgoing.get(vertex)) {
                    if (visited.add(next)) pending.push(next);
                }
            }
            result.add(String.join("", component));
        }
        return result;
    }

    private List<String> finishingOrder() {
        record Frame(String vertex, Iterator<String> edges) {}
        List<String> order = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Deque<Frame> pending = new ArrayDeque<>();
        for (String start : outgoing.keySet()) {
            if (!visited.add(start)) continue;
            pending.push(new Frame(start, outgoing.get(start).iterator()));
            while (!pending.isEmpty()) {
                Frame frame = pending.peek();
                if (frame.edges().hasNext()) {
                    String next = frame.edges().next();
                    if (visited.add(next)) pending.push(new Frame(next, outgoing.get(next).iterator()));
                } else {
                    order.add(pending.pop().vertex());
                }
            }
        }
        return order;
    }
}
