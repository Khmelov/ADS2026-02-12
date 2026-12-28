package by.it.group510901.oblavatskaya.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine();

        // вершины — строки
        Set<String> vertices = new TreeSet<>();
        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();
                vertices.add(u); vertices.add(v); // добавляю v в список соседей u

                // чтобы дубликаты ребер не ломали вхождения
                boolean added = adj.computeIfAbsent(u, k -> new HashSet<>()).add(v);
                if (added) {   // если новое
                    inDegree.put(v, inDegree.getOrDefault(v, 0) + 1);
                }
                inDegree.putIfAbsent(u, 0); // у u должна быть запись, даже если 0
            }
        }

        for (String v : vertices) {
            adj.putIfAbsent(v, new HashSet<>());        // если нет соседей — пустой список
            inDegree.putIfAbsent(v, 0);                 // если не было — 0
        }

        // по алфавиту
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) {
                queue.add(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String u = queue.poll();      // беру мин по алфавиту
            result.add(u);

            for (String v : adj.get(u)) {           // убираю ребро u-v
                inDegree.put(v, inDegree.get(v) - 1);
                if (inDegree.get(v) == 0) {
                    queue.add(v);
                }
            }
        }

           StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            sb.append(result.get(i));
            if (i < result.size() - 1) sb.append(" ");
        }
        System.out.println(sb.toString());
    }
}