package by.it.group551003.hirzhon.lesson13;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class GraphB {

    private static boolean detectCycle(String node, Map<String, Set<String>> adj, Map<String, Integer> state) {
        state.put(node, 1);
        Set<String> neighbors = adj.get(node);
        if (neighbors != null) {
            for (String nxt : neighbors) {
                int st = state.getOrDefault(nxt, 0);
                if (st == 1) return true;
                if (st == 0 && detectCycle(nxt, adj, state)) return true;
            }
        }
        state.put(node, 2);
        return false;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            System.out.println("no");
            return;
        }
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            System.out.println("no");
            return;
        }

        Map<String, Set<String>> adj = new HashMap<>();
        for (String edge : raw.split(",")) {
            String[] ends = edge.split("->");
            if (ends.length != 2) continue;
            String from = ends[0].trim();
            String to = ends[1].trim();
            adj.computeIfAbsent(from, k -> new HashSet<>()).add(to);
            adj.computeIfAbsent(to, k -> new HashSet<>());
        }

        Map<String, Integer> state = new HashMap<>();
        boolean cyclic = false;
        for (String v : adj.keySet()) {
            if (state.getOrDefault(v, 0) == 0) {
                if (detectCycle(v, adj, state)) {
                    cyclic = true;
                    break;
                }
            }
        }

        System.out.println(cyclic ? "yes" : "no");
    }
}
