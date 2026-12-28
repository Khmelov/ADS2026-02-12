package by.it.group510901.kostykovich.lesson13;
import java.util.*;
public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        Map<String, List<String>> graph = new HashMap<>();
        Map<String, List<String>> reversedGraph = new HashMap<>();
        Set<String> allNodes = new TreeSet<>();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] nodes = edge.trim().split("->");
            if (nodes.length < 2) {
                continue;
            }
            String from = nodes[0].trim();
            String to = nodes[1].trim();

            allNodes.add(from);
            allNodes.add(to);

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            graph.get(from).add(to);

            reversedGraph.putIfAbsent(from, new ArrayList<>());
            reversedGraph.putIfAbsent(to, new ArrayList<>());
            reversedGraph.get(to).add(from);
        }

        for (List<String> neighbors : graph.values()) {
            Collections.sort(neighbors);
        }
        for (List<String> neighbors : reversedGraph.values()) {
            Collections.sort(neighbors);
        }

        Set<String> visited = new HashSet<>();
        Deque<String> stocksStack = new ArrayDeque<>();

        for (String node : allNodes) {
            if (!visited.contains(node)) {
                dfsFirst(node, graph, visited, stocksStack);
            }
        }

        visited.clear();
        while (!stocksStack.isEmpty()) {
            String current = stocksStack.pop();
            if (!visited.contains(current)) {
                List<String> component = new ArrayList<>();
                dfsSecond(current, reversedGraph, visited, component);

                Collections.sort(component);
                System.out.println(String.join("", component));
            }
        }
    }

    private static void dfsFirst(String current, Map<String, List<String>> graph,
                                 Set<String> visited, Deque<String> finishStack) {
        visited.add(current);
        for (String neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsFirst(neighbor, graph, visited, finishStack);
            }
        }
        finishStack.push(current);
    }

    private static void dfsSecond(String current, Map<String, List<String>> reversedGraph,
                                  Set<String> visited, List<String> component) {
        visited.add(current);
        component.add(current);
        for (String neighbor : reversedGraph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsSecond(neighbor, reversedGraph, visited, component);
            }
        }
    }
}
