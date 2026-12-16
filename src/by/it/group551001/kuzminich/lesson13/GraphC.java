package by.it.group551001.kuzminich.lesson13;

import java.util.*;

public class GraphC {
    static Map<String, Set<String>> adj = new TreeMap<>();    // исходный граф
    static Map<String, Set<String>> radj = new TreeMap<>();   // граф с обращёнными рёбрами

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] ft = part.split("->");
            String from = ft[0].trim();
            String to = ft[1].trim();

            adj.computeIfAbsent(from, k -> new TreeSet<>());
            adj.computeIfAbsent(to, k -> new TreeSet<>());
            radj.computeIfAbsent(from, k -> new TreeSet<>());
            radj.computeIfAbsent(to, k -> new TreeSet<>());

            adj.get(from).add(to);
            radj.get(to).add(from);
        }

        // Шаг 1: поиск в глубину по исходному графу, запоминаем порядок завершения вершин
        Set<String> visited = new HashSet<>();
        Deque<String> finishOrder = new ArrayDeque<>();  // сверху - вершина, завершённая последней
        for (String v : adj.keySet()) {
            if (!visited.contains(v)) {
                dfs1(v, visited, finishOrder);
            }
        }

        // Шаг 2: поиск в глубину по обращённому графу в порядке убывания времени завершения
        visited.clear();
        List<List<String>> components = new ArrayList<>();
        while (!finishOrder.isEmpty()) {
            String v = finishOrder.pop();
            if (!visited.contains(v)) {
                List<String> comp = new ArrayList<>();
                dfs2(v, visited, comp);
                Collections.sort(comp);
                components.add(comp);
            }
        }

        for (List<String> comp : components) {
            System.out.println(String.join("", comp));
        }
    }

    static void dfs1(String v, Set<String> visited, Deque<String> finishOrder) {
        visited.add(v);
        for (String w : adj.get(v)) {
            if (!visited.contains(w)) dfs1(w, visited, finishOrder);
        }
        finishOrder.push(v);
    }

    static void dfs2(String v, Set<String> visited, List<String> comp) {
        visited.add(v);
        comp.add(v);
        for (String w : radj.get(v)) {
            if (!visited.contains(w)) dfs2(w, visited, comp);
        }
    }
}