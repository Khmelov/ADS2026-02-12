package by.it.group551004.sharkevich.lesson13;

import java.util.*;

public class GraphC {
    static Map<String, List<String>> adj = new HashMap<>();
    static Map<String, Integer> index = new HashMap<>();
    static Map<String, Integer> lowlink = new HashMap<>();
    static Set<String> onStack = new HashSet<>();
    static Deque<String> stack = new ArrayDeque<>();
    static int idx = 0;
    static List<List<String>> sccs = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.nextLine().trim();

        Set<String> vertices = new TreeSet<>();
        if (!line.isEmpty()) {
            for (String edge : line.split(",")) {
                String[] parts = edge.split("->");
                if (parts.length != 2) continue;
                String from = parts[0].trim();
                String to = parts[1].trim();
                vertices.add(from);
                vertices.add(to);
                adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
            }
        }
        for (String v : vertices) {
            adj.putIfAbsent(v, new ArrayList<>());
        }

        for (String v : vertices) {
            if (!index.containsKey(v)) {
                strongconnect(v);
            }
        }

        Map<String, Integer> compId = new HashMap<>();
        for (int i = 0; i < sccs.size(); i++) {
            for (String v : sccs.get(i)) {
                compId.put(v, i);
            }
        }

        int n = sccs.size();
        Set<Integer>[] condAdj = new Set[n];
        for (int i = 0; i < n; i++) condAdj[i] = new HashSet<>();
        int[] indeg = new int[n];

        for (String u : vertices) {
            int cu = compId.get(u);
            for (String v : adj.get(u)) {
                int cv = compId.get(v);
                if (cu != cv && condAdj[cu].add(cv)) {
                    indeg[cv]++;
                }
            }
        }

        String[] minVertex = new String[n];
        for (int i = 0; i < n; i++) {
            minVertex[i] = Collections.min(sccs.get(i));
        }

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> minVertex[a].compareTo(minVertex[b]));
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) pq.offer(i);
        }

        List<Integer> order = new ArrayList<>();
        while (!pq.isEmpty()) {
            int c = pq.poll();
            order.add(c);
            for (int nc : condAdj[c]) {
                indeg[nc]--;
                if (indeg[nc] == 0) pq.offer(nc);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (int c : order) {
            List<String> comp = new ArrayList<>(sccs.get(c));
            Collections.sort(comp);
            sb.append(String.join("", comp)).append("\n");
        }
        System.out.print(sb);
    }

    static void strongconnect(String v) {
        index.put(v, idx);
        lowlink.put(v, idx);
        idx++;
        stack.push(v);
        onStack.add(v);

        for (String w : adj.getOrDefault(v, Collections.emptyList())) {
            if (!index.containsKey(w)) {
                strongconnect(w);
                lowlink.put(v, Math.min(lowlink.get(v), lowlink.get(w)));
            } else if (onStack.contains(w)) {
                lowlink.put(v, Math.min(lowlink.get(v), index.get(w)));
            }
        }

        if (lowlink.get(v).equals(index.get(v))) {
            List<String> comp = new ArrayList<>();
            String w;
            do {
                w = stack.pop();
                onStack.remove(w);
                comp.add(w);
            } while (!w.equals(v));
            sccs.add(comp);
        }
    }
}