package by.it.group551003.hirzhon.lesson13;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;

public class GraphC {

    private static void dfsOrder(String v, Map<String, Set<String>> adj, Set<String> seen, List<String> finishOrder) {
        seen.add(v);
        for (String nxt : adj.get(v)) {
            if (!seen.contains(nxt)) dfsOrder(nxt, adj, seen, finishOrder);
        }
        finishOrder.add(v);
    }

    private static void dfsCollect(String v, Map<String, Set<String>> revAdj, Set<String> seen, List<String> comp) {
        seen.add(v);
        comp.add(v);
        for (String nxt : revAdj.get(v)) {
            if (!seen.contains(nxt)) dfsCollect(nxt, revAdj, seen, comp);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) return;

        Map<String, Set<String>> adj = new HashMap<>();
        Map<String, Set<String>> revAdj = new HashMap<>();
        TreeSet<String> allVertices = new TreeSet<>();

        for (String edge : raw.split(",")) {
            String[] ends = edge.split("->");
            if (ends.length != 2) continue;
            String u = ends[0].trim();
            String v = ends[1].trim();
            allVertices.add(u);
            allVertices.add(v);
            adj.computeIfAbsent(u, k -> new TreeSet<>()).add(v);
            adj.computeIfAbsent(v, k -> new TreeSet<>());
            revAdj.computeIfAbsent(v, k -> new TreeSet<>()).add(u);
            revAdj.computeIfAbsent(u, k -> new TreeSet<>());
        }

        Set<String> visited = new HashSet<>();
        List<String> finishOrder = new ArrayList<>(allVertices.size());
        for (String v : allVertices) {
            if (!visited.contains(v)) dfsOrder(v, adj, visited, finishOrder);
        }

        visited.clear();
        List<String> compLabels = new ArrayList<>();
        Map<String, Integer> vertexComp = new HashMap<>();

        for (int i = finishOrder.size() - 1; i >= 0; i--) {
            String v = finishOrder.get(i);
            if (!visited.contains(v)) {
                List<String> members = new ArrayList<>();
                dfsCollect(v, revAdj, visited, members);
                Collections.sort(members);
                int cid = compLabels.size();
                StringBuilder label = new StringBuilder();
                for (String m : members) {
                    label.append(m);
                    vertexComp.put(m, cid);
                }
                compLabels.add(label.toString());
            }
        }

        int numComps = compLabels.size();
        List<Set<Integer>> dag = new ArrayList<>(numComps);
        int[] inDeg = new int[numComps];
        for (int i = 0; i < numComps; i++) {
            dag.add(new HashSet<>());
        }
        for (Map.Entry<String, Set<String>> entry : adj.entrySet()) {
            int cu = vertexComp.get(entry.getKey());
            for (String dst : entry.getValue()) {
                int cv = vertexComp.get(dst);
                if (cu != cv && dag.get(cu).add(cv)) inDeg[cv]++;
            }
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> compLabels.get(a).compareTo(compLabels.get(b)));
        for (int i = 0; i < numComps; i++) {
            if (inDeg[i] == 0) pq.add(i);
        }

        StringBuilder out = new StringBuilder();
        while (!pq.isEmpty()) {
            int cur = pq.poll();
            if (out.length() > 0) out.append('\n');
            out.append(compLabels.get(cur));
            for (int nxt : dag.get(cur)) {
                if (--inDeg[nxt] == 0) pq.add(nxt);
            }
        }
        System.out.println(out);
    }
}
