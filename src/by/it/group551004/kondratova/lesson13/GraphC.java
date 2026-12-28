package by.it.group551004.kondratova.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();
        scanner.close();

        // Граф на строках; используем TreeMap/TreeSet для детерминированного порядка
        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Set<String>> radj = new TreeMap<>();

        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.computeIfAbsent(u, k -> new TreeSet<>()).add(v);
            adj.computeIfAbsent(v, k -> new TreeSet<>());
            radj.computeIfAbsent(u, k -> new TreeSet<>());
            radj.computeIfAbsent(v, k -> new TreeSet<>()).add(u);
        }

        // ---------- 1-й проход DFS по исходному графу: порядок выхода ----------
        Set<String> visited = new HashSet<>();
        Deque<String> finishOrder = new ArrayDeque<>();
        for (String v : adj.keySet()) {
            if (!visited.contains(v)) {
                dfsFinish(v, adj, visited, finishOrder);
            }
        }

        // ---------- 2-й проход DFS по обратному графу в обратном порядке ----------
        visited.clear();
        List<List<String>> components = new ArrayList<>();
        while (!finishOrder.isEmpty()) {
            String v = finishOrder.pollLast(); // берём в порядке убывания времени выхода
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfsCollect(v, radj, visited, comp);
                Collections.sort(comp); // лексикографический порядок внутри компоненты
                components.add(comp);
            }
        }

        // ---------- Строим конденсацию и топологически сортируем компоненты ----------
        // Конденсация: компонента — узел. Рёбра между компонентами задают порядок «исток → сток».
        int n = components.size();
        // индексация вершина → номер компоненты
        Map<String, Integer> compOf = new HashMap<>();
        for (int i = 0; i < n; i++) {
            for (String v : components.get(i)) compOf.put(v, i);
        }

        // Рёбра конденсации (DAG, т.к. внутри компонент циклы, между — нет)
        Set<Integer>[] cAdj = new Set[n];
        int[] cIn = new int[n];
        for (int i = 0; i < n; i++) cAdj[i] = new TreeSet<>();
        for (String u : adj.keySet()) {
            int cu = compOf.get(u);
            for (String v : adj.get(u)) {
                int cv = compOf.get(v);
                if (cu != cv && cAdj[cu].add(cv)) {
                    cIn[cv]++;
                }
            }
        }

        // Топологическая сортировка конденсации (Kahn) — детерминированно, по номеру компоненты
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int i = 0; i < n; i++) if (cIn[i] == 0) pq.offer(i);

        StringBuilder out = new StringBuilder();
        while (!pq.isEmpty()) {
            int c = pq.poll();
            for (String v : components.get(c)) out.append(v);
            out.append('\n');
            for (int nx : cAdj[c]) {
                if (--cIn[nx] == 0) pq.offer(nx);
            }
        }

        System.out.print(out);
    }

    // DFS: обходим в возрастающем порядке, кладём в стек по выходу
    private static void dfsFinish(String v, Map<String, Set<String>> adj,
                                  Set<String> visited, Deque<String> finishOrder) {
        Deque<Object[]> stack = new ArrayDeque<>();
        stack.push(new Object[]{v, adj.getOrDefault(v, Collections.emptySet()).iterator()});
        visited.add(v);
        while (!stack.isEmpty()) {
            Object[] top = stack.peek();
            @SuppressWarnings("unchecked")
            Iterator<String> it = (Iterator<String>) top[1];
            if (it.hasNext()) {
                String nx = it.next();
                if (!visited.contains(nx)) {
                    visited.add(nx);
                    stack.push(new Object[]{nx, adj.getOrDefault(nx, Collections.emptySet()).iterator()});
                }
            } else {
                finishOrder.addLast((String) top[0]); // порядок выхода
                stack.pop();
            }
        }
    }

    private static void dfsCollect(String v, Map<String, Set<String>> adj,
                                   Set<String> visited, List<String> comp) {
        Deque<String> stack = new ArrayDeque<>();
        stack.push(v);
        visited.add(v);
        while (!stack.isEmpty()) {
            String cur = stack.pop();
            comp.add(cur);
            for (String nx : adj.getOrDefault(cur, Collections.emptySet())) {
                if (!visited.contains(nx)) {
                    visited.add(nx);
                    stack.push(nx);
                }
            }
        }
    }
}