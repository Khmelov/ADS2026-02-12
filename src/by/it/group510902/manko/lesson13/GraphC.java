package by.it.group510902.manko.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "";
        if (line.isEmpty()) return;

        // Собираем вершины и рёбра
        TreeSet<String> vertices = new TreeSet<>();
        List<String[]> edges = new ArrayList<>();
        for (String part : line.split(",")) {
            String[] ab = part.split("->");
            String a = ab[0].trim(), b = ab[1].trim();
            vertices.add(a);
            vertices.add(b);
            edges.add(new String[]{a, b});
        }

        Map<String, List<String>> g = new HashMap<>();
        Map<String, List<String>> gr = new HashMap<>();
        for (String v : vertices) { g.put(v, new ArrayList<>()); gr.put(v, new ArrayList<>()); }
        for (String[] e : edges) {
            g.get(e[0]).add(e[1]);
            gr.get(e[1]).add(e[0]);
        }

        // 1-й проход: порядок завершения DFS по исходному графу
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        for (String v : vertices) if (!visited.contains(v)) dfs1(v, g, visited, stack);

        // 2-й проход: DFS по обратному графу в порядке убывания времени завершения
        visited.clear();
        List<List<String>> components = new ArrayList<>();
        while (!stack.isEmpty()) {
            String v = stack.pop();
            if (visited.contains(v)) continue;
            List<String> comp = new ArrayList<>();
            dfs2(v, gr, visited, comp);
            Collections.sort(comp);           // лексикографический порядок внутри компоненты
            components.add(comp);
        }

        // Порядок компонент: исток -> сток. Строим граф компонент и топосортируем.
        // Индекс компоненты для каждой вершины
        Map<String, Integer> compOf = new HashMap<>();
        for (int i = 0; i < components.size(); i++)
            for (String v : components.get(i)) compOf.put(v, i);

        int c = components.size();
        int[] indeg = new int[c];
        Set<Long> seenEdges = new HashSet<>();
        List<List<Integer>> cadj = new ArrayList<>();
        for (int i = 0; i < c; i++) cadj.add(new ArrayList<>());
        for (String[] e : edges) {
            int a = compOf.get(e[0]), b = compOf.get(e[1]);
            if (a == b) continue;
            long key = (long) a * c + b;
            if (seenEdges.add(key)) {
                cadj.get(a).add(b);
                indeg[b]++;
            }
        }

        // Топосортировка с приоритетом по минимальному имени в компоненте (лексикографический порядок компонент)
        PriorityQueue<Integer> pq = new PriorityQueue<>(
                Comparator.comparing(i -> components.get(i).get(0)));
        for (int i = 0; i < c; i++) if (indeg[i] == 0) pq.add(i);

        List<Integer> order = new ArrayList<>();
        while (!pq.isEmpty()) {
            int u = pq.poll();
            order.add(u);
            for (int v : cadj.get(u)) if (--indeg[v] == 0) pq.add(v);
        }

        // Вывод
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < order.size(); i++) {
            if (i > 0) sb.append('\n');
            List<String> comp = components.get(order.get(i));
            for (String v : comp) sb.append(v);
        }
        System.out.println(sb);
    }

    private static void dfs1(String u, Map<String, List<String>> g,
                             Set<String> visited, Deque<String> stack) {
        visited.add(u);
        for (String v : g.get(u)) if (!visited.contains(v)) dfs1(v, g, visited, stack);
        stack.push(u);
    }

    private static void dfs2(String u, Map<String, List<String>> gr,
                             Set<String> visited, List<String> comp) {
        visited.add(u);
        comp.add(u);
        for (String v : gr.get(u)) if (!visited.contains(v)) dfs2(v, gr, visited, comp);
    }
}