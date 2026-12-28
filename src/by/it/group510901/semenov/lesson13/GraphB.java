package by.it.group510901.semenov.lesson13;

import java.util.*;

public class GraphB {
    // Цвета для DFS:
    // 0 = белый  — не посещали
    // 1 = серый  — в текущем стеке рекурсии (предок)
    // 2 = чёрный — полностью обработан
    private static final int WHITE = 0;
    private static final int GRAY  = 1;
    private static final int BLACK = 2;

    private static Map<String, List<String>> adj;
    private static Map<String, Integer> color;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine().trim();

        // ---------- 1. Парсинг входной строки ----------
        Set<String> vertices = new TreeSet<>();          // все вершины
        adj = new HashMap<>();                           // список смежности
        color = new HashMap<>();                         // цвет вершины

        if (!line.isEmpty()) {
            String[] edges = line.split("\\s*,\\s*");
            for (String edge : edges) {
                String[] parts = edge.split("\\s*->\\s*");
                String from = parts[0].trim();
                String to   = parts[1].trim();

                vertices.add(from);
                vertices.add(to);

                adj.computeIfAbsent(from, k -> new ArrayList<>()).add(to);
                // Вершина-сток может не быть ключом в adj, но должна быть в color
                adj.putIfAbsent(to, new ArrayList<>());
            }
        }

        for (String v : vertices) {
            color.put(v, WHITE);
        }

        // ---------- 2. DFS из каждой белой вершины ----------
        boolean hasCycle = false;
        for (String v : vertices) {
            if (color.get(v) == WHITE && hasCycle(v)) {
                hasCycle = true;
                break;
            }
        }

        // ---------- 3. Вывод ----------
        System.out.println(hasCycle ? "yes" : "no");
    }

    // DFS: возвращает true, если найден цикл, достижимый из v
    private static boolean hasCycle(String v) {
        color.put(v, GRAY);          // входим в вершину — серый

        for (String neighbor : adj.getOrDefault(v, Collections.emptyList())) {
            int c = color.get(neighbor);

            if (c == GRAY) {
                // Наткнулись на серого — это предок в текущем стеке → цикл
                return true;
            }
            if (c == WHITE && hasCycle(neighbor)) {
                return true;
            }
            // если BLACK — уже полностью обработан, цикла отсюда нет
        }

        color.put(v, BLACK);         // выходим — чёрный
        return false;
    }
}
