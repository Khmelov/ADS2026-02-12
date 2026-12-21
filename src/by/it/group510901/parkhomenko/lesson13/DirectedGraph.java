package by.it.group510901.parkhomenko.lesson13;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.TreeMap;

// Ориентированный граф для заданий A, B и C.
final class DirectedGraph {

    // Список смежности — вершина и её исходящие соседи.
    private final Map<String, List<String>> edges = new TreeMap<>();

    // Строим граф по строке рёбер вида A -> B, B -> C.
    static DirectedGraph read() {
        Scanner input = new Scanner(System.in);
        DirectedGraph graph = new DirectedGraph();
        if (!input.hasNextLine()) {
            return graph;
        }
        String line = input.nextLine().strip();
        if (!line.isEmpty()) {
            for (String edge : line.split(",", -1)) {
                // -1 сохраняет пустые части для проверки ввода.
                String[] vertices = edge.split("->", -1);
                if (vertices.length != 2 || vertices[0].isBlank() || vertices[1].isBlank()) {
                    throw new IllegalArgumentException("Некорректная запись ребра: " + edge);
                }
                graph.addEdge(vertices[0].strip(), vertices[1].strip());
            }
        }
        return graph;
    }

    // Добавляем направленное ребро from → to.
    private void addEdge(String from, String to) {
        edges.computeIfAbsent(from, key -> new ArrayList<>()).add(to);
        // Учитываем и вершины без исходящих рёбер.
        edges.computeIfAbsent(to, key -> new ArrayList<>());
    }

    // Возвращаем все вершины в порядке их имён.
    Iterable<String> vertices() {
        return edges.keySet();
    }

    // Возвращаем соседей по исходящим рёбрам.
    List<String> neighbors(String vertex) {
        return edges.get(vertex);
    }

    // Возвращаем число вершин.
    int size() {
        return edges.size();
    }

    // Создаём граф с обратным направлением всех рёбер.
    DirectedGraph reversed() {
        DirectedGraph result = new DirectedGraph();
        for (Map.Entry<String, List<String>> entry : edges.entrySet()) {
            for (String neighbor : entry.getValue()) {
                result.addEdge(neighbor, entry.getKey());
            }
        }
        return result;
    }

    // Топологическая сортировка по алгоритму Кана.
    List<String> topologicalOrder() {
        // Считаем количество входящих рёбер каждой вершины
        Map<String, Integer> incoming = new HashMap<>();
        for (String vertex : vertices()) {
            incoming.put(vertex, 0);
        }
        for (List<String> neighbors : edges.values()) {
            for (String neighbor : neighbors) {
                incoming.put(neighbor, incoming.get(neighbor) + 1);
            }
        }

        PriorityQueue<String> ready = new PriorityQueue<>();
        // Находим вершины без входящих рёбер.
        for (String vertex : vertices()) {
            if (incoming.get(vertex) == 0) {
                //Добавляем их в очередь.
                ready.add(vertex);
            }
        }
        // 5. Добавляем её в результат
        List<String> order = new ArrayList<>();
        // 8. Повторяем, пока очередь не опустеет.
        while (!ready.isEmpty()) {
            //4. Достаём вершину из очереди
            String vertex = ready.remove();
            order.add(vertex);
            // 6. Уменьшаем количество входящих рёбер её соседей
            for (String neighbor : neighbors(vertex)) {
                int remaining = incoming.get(neighbor) - 1;
                incoming.put(neighbor, remaining);
                // Если входящих рёбер не осталось, сосед готов.
                if (remaining == 0) {
                    ready.add(neighbor);
                }
            }
        }
        return order;
    }
}
