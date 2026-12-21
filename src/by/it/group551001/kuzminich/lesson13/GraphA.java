package by.it.group551001.kuzminich.lesson13;


import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";

        Map<String, Set<String>> adj = new TreeMap<>();   // вершина -> её потомки
        Map<String, Integer> indeg = new TreeMap<>();     // вершина -> число входящих рёбер

        for (String part : line.split(",")) {
            part = part.trim();
            if (part.isEmpty()) continue;
            String[] ft = part.split("->");
            String from = ft[0].trim();
            String to = ft[1].trim();

            adj.computeIfAbsent(from, k -> new TreeSet<>());
            adj.computeIfAbsent(to, k -> new TreeSet<>());
            indeg.putIfAbsent(from, 0);
            indeg.putIfAbsent(to, 0);

            // повторяющееся ребро считаем один раз
            if (adj.get(from).add(to)) {
                indeg.merge(to, 1, Integer::sum);
            }
        }

        // очередь с приоритетом: всегда достаём лексикографически наименьшую вершину
        PriorityQueue<String> ready = new PriorityQueue<>();
        for (Map.Entry<String, Integer> e : indeg.entrySet()) {
            if (e.getValue() == 0) ready.add(e.getKey());
        }

        List<String> result = new ArrayList<>();
        while (!ready.isEmpty()) {
            String v = ready.poll(); // достаёт наименьший элемент
            result.add(v);
            for (String w : adj.get(v)) {
                if (indeg.merge(w, -1, Integer::sum) == 0) {
                    ready.add(w);
                }
            }
        }

        // если в графе есть цикл, часть вершин сюда не попадёт
        System.out.println(String.join(" ", result));
    }
}