package by.it.group510901.halavachou.lesson13;

import java.util.*;

public class GraphC {
    static Map<String, List<String>> adj = new HashMap<>();
    static Map<String, List<String>> radj = new HashMap<>();
    static Set<String> visited = new HashSet<>();
    static List<String> order = new ArrayList<>();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) {
            return;
        }

        Set<String> vertices = new TreeSet<>();
        String[] pairs = line.split(",");
        for (String pair : pairs) {
            String[] parts = pair.trim().split("->");
            if (parts.length < 2) {
                continue;
            }
            String u = parts[0].trim();
            String v = parts[1].trim();

            vertices.add(u);
            vertices.add(v);

            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            radj.computeIfAbsent(v, k -> new ArrayList<>()).add(u);
        }

        for (String v : vertices) {
            adj.putIfAbsent(v, new ArrayList<>());
            radj.putIfAbsent(v, new ArrayList<>());
        }

        for (String v : vertices) {
            if (!visited.contains(v)) {
                dfs1(v);
            }
        }

        visited.clear();
        Collections.reverse(order);

        for (String v : order) {
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>();
                dfs2(v, component);
                Collections.sort(component);
                StringBuilder sb = new StringBuilder();
                for (String s : component) {
                    sb.append(s);
                }
                System.out.println(sb.toString());
            }
        }
    }

    static void dfs1(String u) {
        visited.add(u);
        for (String v : adj.get(u)) {
            if (!visited.contains(v)) {
                dfs1(v);
            }
        }
        order.add(u);
    }

    static void dfs2(String u, List<String> component) {
        visited.add(u);
        component.add(u);
        for (String v : radj.get(u)) {
            if (!visited.contains(v)) {
                dfs2(v, component);
            }
        }
    }
}

