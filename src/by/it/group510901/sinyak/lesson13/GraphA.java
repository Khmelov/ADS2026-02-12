package by.it.group510901.sinyak.lesson13;

import java.util.*;

public class GraphA {

    private static final Map<String, List<String>> Graph = new HashMap<>();
    private static final Map<String, Integer> inDegree = new HashMap<>();
    private static final List<String> order = new ArrayList<>();

    public static void main(String[] args) {
        Graph.clear();
        inDegree.clear();
        order.clear();

        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();
        parse(input);
        topologicalSort();
        System.out.print(new GraphA());
    }

    private static void parse(String inp) {
        StringBuilder sb = new StringBuilder();
        String key = null;

        for (int i = 0; i < inp.length(); i++) {
            char ch = inp.charAt(i);

            if (ch == '-' && i + 1 < inp.length() && inp.charAt(i + 1) == '>') {
                key = sb.toString().trim();
                sb.setLength(0);
                i++;
            } else if (ch == ',') {
                addEdge(key, sb.toString().trim());
                sb.setLength(0);
                key = null;
            } else {
                sb.append(ch);
            }
        }

        if (key != null && sb.length() > 0) {
            addEdge(key, sb.toString().trim());
        }
    }

    private static void addEdge(String key, String value) {
        Graph.computeIfAbsent(key, k -> new ArrayList<>()).add(value);

        // Регистрируем обе вершины в карте входящих степеней
        inDegree.putIfAbsent(key, 0);
        inDegree.put(value, inDegree.getOrDefault(value, 0) + 1);
    }

    private static void topologicalSort() { // Алгоритм Кана
        // PriorityQueue автоматически сортирует строки в алфавитном порядке
        PriorityQueue<String> queue = new PriorityQueue<>();

        // Добавляем все вершины, в которые не входит ни одно ребро
        for (var entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.offer(entry.getKey());
            }
        }

        while (!queue.isEmpty()) {
            // Достаём самую маленькую по алфавиту доступную вершину
            String current = queue.poll();
            order.add(current);

            // Уменьшаем счётчик входящих рёбер у всех соседей
            for (String neighbour : Graph.getOrDefault(current, Collections.emptyList())) {
                int updatedDegree = inDegree.get(neighbour) - 1;
                inDegree.put(neighbour, updatedDegree);
                if (updatedDegree == 0) {
                    queue.offer(neighbour);
                }
            }
        }
    }

    @Override
    public String toString() {
        return String.join(" ", order);
    }
}

