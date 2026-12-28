package by.it.group510901.kushnerevich.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;
        String input = scanner.nextLine();

        Set<String> vertices = new TreeSet<>();
        Map<String, Set<String>> adj = new TreeMap<>();      // список смежности: вершина -> множество соседей
        Map<String, Integer> inDegree = new TreeMap<>();     // входящая степень каждой вершины

        String[] edges = input.split(",\\s*");
        for (String edge : edges) {
            String[] parts = edge.split("\\s*->\\s*");
            if (parts.length == 2) {
                String u = parts[0].trim();
                String v = parts[1].trim();
                vertices.add(u); vertices.add(v);

                // c помощью Hashset создаем защиту от дубликатов ребер
                boolean added = adj.computeIfAbsent(u, k -> new HashSet<>()).add(v);
                if (added) {
                    inDegree.put(v, inDegree.getOrDefault(v, 0) + 1);
                }
                inDegree.putIfAbsent(u, 0);
            }
        }

        // добавляем пустые списки для висячих вершин
        for (String v : vertices) {
            adj.putIfAbsent(v, new HashSet<>());
            inDegree.putIfAbsent(v, 0);
        }

        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) {
                queue.add(v); // вершины без зависимостей — с них можно начинать
            }
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String u = queue.poll(); // достаём минимальную вершину с нулевой степенью
            result.add(u);

            // убираем вершину из графа: уменьшаем степени всех её соседей
            // когда степень соседа стала 0 — все его зависимости выполнены, кладём в очередь
            for (String v : adj.get(u)) {
                inDegree.put(v, inDegree.get(v) - 1);
                if (inDegree.get(v) == 0) {
                    queue.add(v);
                }
            }
        }

        // формируем строку через пробел
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < result.size(); i++) {
            sb.append(result.get(i));
            if (i < result.size() - 1) sb.append(" ");
        }
        System.out.println(sb.toString());
    }
}