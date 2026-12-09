package by.it.group551003.kovalchuk.lesson13;

import java.util.*;

public class GraphB {

    static Map<String, List<String>> graph = new HashMap<>();
    static Set<String> visited = new HashSet<>();
    static Set<String> visiting = new HashSet<>();

    static boolean hasCycle(String v) {
        if (visiting.contains(v))
            return true;

        if (visited.contains(v))
            return false;

        visiting.add(v);

        for (String next : graph.get(v)) {
            if (hasCycle(next))
                return true;
        }

        visiting.remove(v);
        visited.add(v);
        return false;
    }

    public static void main(String[] args) {
        graph.clear();
        visited.clear();
        visiting.clear();

        Scanner sc = new Scanner(System.in);
        String input = sc.nextLine();

        String[] edges = input.split(", ");

        for (String edge : edges) {
            String[] parts = edge.split("->");

            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
        }

        boolean cycle = false;

        for (String v : graph.keySet()) {
            if (!visited.contains(v) && hasCycle(v)) {
                cycle = true;
                break;
            }
        }

        System.out.println(cycle ? "yes" : "no");
    }
}
