package by.it.group551003.guk.lesson13;
import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        Map<Character, List<Character>> graph = new HashMap<>();
        Set<Character> nodes = new TreeSet<>();

        if (!line.isEmpty()) {
            String[] edges = line.split(",");
            for (String edge : edges) {
                String[] parts = edge.split("->");
                char from = parts[0].trim().charAt(0);
                char to = parts[1].trim().charAt(0);
                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                nodes.add(from);
                nodes.add(to);
            }
        }

        Set<Character> visited = new HashSet<>();
        Deque<Character> stack = new ArrayDeque<>();
        for (char node : nodes) {
            if (!visited.contains(node)) {
                dfsOrder(node, graph, visited, stack);
            }
        }

        Map<Character, List<Character>> reversed = new HashMap<>();
        for (char node : nodes) {
            reversed.put(node, new ArrayList<>());
        }
        for (Map.Entry<Character, List<Character>> entry : graph.entrySet()) {
            for (char to : entry.getValue()) {
                reversed.computeIfAbsent(to, k -> new ArrayList<>()).add(entry.getKey());
            }
        }

        Set<Character> assigned = new HashSet<>();
        List<List<Character>> components = new ArrayList<>();

        while (!stack.isEmpty()) {
            char node = stack.pop();
            if (!assigned.contains(node)) {
                List<Character> component = new ArrayList<>();
                dfsCollect(node, reversed, assigned, component);
                Collections.sort(component);
                components.add(component);
            }
        }

        Map<Character, Integer> compIndex = new HashMap<>();
        for (int i = 0; i < components.size(); i++) {
            for (char c : components.get(i)) {
                compIndex.put(c, i);
            }
        }

        int n = components.size();
        Set<Integer>[] dag = new HashSet[n];
        for (int i = 0; i < n; i++) {
            dag[i] = new HashSet<>();
        }
        int[] inDegree = new int[n];

        for (Map.Entry<Character, List<Character>> entry : graph.entrySet()) {
            int fromComp = compIndex.get(entry.getKey());
            for (char to : entry.getValue()) {
                int toComp = compIndex.get(to);
                if (fromComp != toComp && dag[fromComp].add(toComp)) {
                    inDegree[toComp]++;
                }
            }
        }

        Deque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int cur = queue.poll();
            order.add(cur);
            for (int next : dag[cur]) {
                if (--inDegree[next] == 0) {
                    queue.add(next);
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int idx : order) {
            for (char c : components.get(idx)) {
                sb.append(c);
            }
            sb.append('\n');
        }
        System.out.print(sb);
    }

    private static void dfsOrder(char node, Map<Character, List<Character>> graph,
                                 Set<Character> visited, Deque<Character> stack) {
        visited.add(node);
        for (char neighbor : graph.getOrDefault(node, Collections.emptyList())) {
            if (!visited.contains(neighbor)) {
                dfsOrder(neighbor, graph, visited, stack);
            }
        }
        stack.push(node);
    }

    private static void dfsCollect(char node, Map<Character, List<Character>> graph,
                                   Set<Character> assigned, List<Character> component) {
        assigned.add(node);
        component.add(node);
        for (char neighbor : graph.getOrDefault(node, Collections.emptyList())) {
            if (!assigned.contains(neighbor)) {
                dfsCollect(neighbor, graph, assigned, component);
            }
        }
    }
}
