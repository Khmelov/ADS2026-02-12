package by.it.group551003.hirzhon.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;

public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) return;

        Map<String, Set<String>> outgoing = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();

        for (String edge : raw.split(",")) {
            String[] ends = edge.split("->");
            if (ends.length != 2) continue;
            String u = ends[0].trim();
            String v = ends[1].trim();
            outgoing.computeIfAbsent(u, k -> new HashSet<>());
            outgoing.computeIfAbsent(v, k -> new HashSet<>());
            inDegree.putIfAbsent(u, 0);
            inDegree.putIfAbsent(v, 0);
            if (outgoing.get(u).add(v)) inDegree.put(v, inDegree.get(v) + 1);
        }

        PriorityQueue<String> ready = new PriorityQueue<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) ready.add(entry.getKey());
        }

        List<String> order = new ArrayList<>(inDegree.size());
        while (!ready.isEmpty()) {
            String cur = ready.poll();
            order.add(cur);
            for (String nxt : outgoing.get(cur)) {
                int rem = inDegree.get(nxt) - 1;
                inDegree.put(nxt, rem);
                if (rem == 0) ready.add(nxt);
            }
        }

        System.out.println(String.join(" ", order));
    }
}
