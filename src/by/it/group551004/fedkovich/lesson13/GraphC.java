package by.it.group551004.fedkovich.lesson13;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class GraphC {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";

        Map<String, Set<String>> adj = new TreeMap<>();

        if (!line.isEmpty()) {
            for (String edge : line.split(",")) {
                String[] parts = edge.trim().split("->");
                if (parts.length != 2)
                    continue;
                String from = parts[0].trim();
                String to = parts[1].trim();
                adj.computeIfAbsent(from, k -> new TreeSet<>());
                adj.computeIfAbsent(to, k -> new TreeSet<>());
                adj.get(from).add(to);
            }
        }

        Map<String, Integer> index = new HashMap<>();
        Map<String, Integer> lowlink = new HashMap<>();
        Deque<String> stack = new ArrayDeque<>();
        Set<String> onStack = new HashSet<>();
        List<List<String>> sccs = new ArrayList<>();
        int[] counter = { 0 };

        for (String v : new ArrayList<>(adj.keySet())) {
            if (!index.containsKey(v)) {
                strongConnect(v, adj, index, lowlink, stack, onStack, sccs, counter);
            }
        }

        for (List<String> scc : sccs) {
            Collections.sort(scc);
        }

        int n = sccs.size();
        Map<String, Integer> compId = new HashMap<>();
        for (int i = 0; i < n; i++) {
            for (String v : sccs.get(i)) {
                compId.put(v, i);
            }
        }

        @SuppressWarnings("unchecked")
        Set<Integer>[] cadj = new Set[n];
        int[] indeg = new int[n];
        for (int i = 0; i < n; i++)
            cadj[i] = new HashSet<>();

        for (String from : adj.keySet()) {
            for (String to : adj.get(from)) {
                int cf = compId.get(from);
                int ct = compId.get(to);
                if (cf != ct && cadj[cf].add(ct)) {
                    indeg[ct]++;
                }
            }
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>(
                (a, b) -> sccs.get(a).get(0).compareTo(sccs.get(b).get(0)));
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0)
                pq.offer(i);
        }

        StringBuilder sb = new StringBuilder();
        boolean first = true;
        while (!pq.isEmpty()) {
            int c = pq.poll();
            if (!first)
                sb.append("\n");
            sb.append(String.join("", sccs.get(c)));
            first = false;
            for (int next : cadj[c]) {
                if (--indeg[next] == 0)
                    pq.offer(next);
            }
        }

        System.out.print(sb.toString());
    }

    private static void strongConnect(String v, Map<String, Set<String>> adj,
            Map<String, Integer> index, Map<String, Integer> lowlink,
            Deque<String> stack, Set<String> onStack,
            List<List<String>> sccs, int[] counter) {
        index.put(v, counter[0]);
        lowlink.put(v, counter[0]);
        counter[0]++;
        stack.push(v);
        onStack.add(v);

        for (String w : adj.getOrDefault(v, Collections.emptySet())) {
            if (!index.containsKey(w)) {
                strongConnect(w, adj, index, lowlink, stack, onStack, sccs, counter);
                lowlink.put(v, Math.min(lowlink.get(v), lowlink.get(w)));
            } else if (onStack.contains(w)) {
                lowlink.put(v, Math.min(lowlink.get(v), index.get(w)));
            }
        }

        if (lowlink.get(v).equals(index.get(v))) {
            List<String> scc = new ArrayList<>();
            while (true) {
                String w = stack.pop();
                onStack.remove(w);
                scc.add(w);
                if (w.equals(v))
                    break;
            }
            sccs.add(scc);
        }
    }
}
