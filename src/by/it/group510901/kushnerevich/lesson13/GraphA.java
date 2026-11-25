package by.it.group510901.kushnerevich.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine();

        // Используем String для вершин, чтобы поддерживать и цифры, и буквы
        Set<String> vertices = new TreeSet<>();
        Map<String, Set<String>> adj = new TreeMap<>();
        Map<String, Integer> inDegree = new TreeMap<>();

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();
                vertices.add(u); vertices.add(v);

                // HashSet, чтобы дубликаты ребер не ломали inDegree
                boolean added = adj.computeIfAbsent(u, k -> new HashSet<>()).add(v);
                if (added) {
                    inDegree.put(v, inDegree.getOrDefault(v, 0) + 1);
                }
                inDegree.putIfAbsent(u, 0);
            }
        }

        // Добавляем пустые списки для висячих вершин
        for (String v : vertices) {
            adj.putIfAbsent(v, new HashSet<>());
            inDegree.putIfAbsent(v, 0);
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) {
                queue.add(v);
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String u = queue.poll();
            result.add(u);

            for (String v : adj.get(u)) {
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