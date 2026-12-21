package by.it.group510901.filimonova.lesson01.lesson13;

import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.TreeSet;

// Топологическая сортировка орграфа (алгоритм Кана).
// Ввод:  0 -> 2, 1 -> 3, 2 -> 3, 0 -> 1
// Вывод: 0 1 2 3
// нужно выписать все вершины так, чтобы каждон ребро шло слева направо
public class GraphA {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = "";
        if (scanner.hasNextLine()) {
            line = scanner.nextLine();
        }
        // граф: вершина -> множество вершин, в которые из неё идут рёбра
        TreeMap<String, TreeSet<String>> graph = readGraph(line);
        System.out.println(topologicalSort(graph));
    }

    // Превращает строку "A -> B, B -> C" в список смежности
    static TreeMap<String, TreeSet<String>> readGraph(String line) {
        TreeMap<String, TreeSet<String>> graph = new TreeMap<>();
        String[] edges = line.split(","); // рёбра разделены запятыми
        for (String edge : edges) {
            String[] parts = edge.split("->"); // слева начало ребра, справа конец
            if (parts.length != 2) {
                continue; // пропускаем пустые/неправильные куски
            }
            String from = parts[0].trim(); // trim() убирает пробелы вокруг имени
            String to = parts[1].trim();
            // каждую вершину добавляем в граф, даже если из неё нет рёбер
            if (!graph.containsKey(from)) {
                graph.put(from, new TreeSet<>());
            }
            if (!graph.containsKey(to)) {
                graph.put(to, new TreeSet<>());
            }
            // TreeSet не хранит повторы, поэтому дубль ребра "2 -> 3, 2 -> 3" учтётся один раз
            graph.get(from).add(to);
        }
        return graph;
    }

    // Алгоритм Кана: каждый раз берём вершину, в которую не входит ни одно ребро
    static String topologicalSort(TreeMap<String, TreeSet<String>> graph) {
        // inDegree - сколько рёбер входит в каждую вершину (полустепень захода)
        TreeMap<String, Integer> inDegree = new TreeMap<>();
        for (String v : graph.keySet()) {
            inDegree.put(v, 0);
        }
        for (String v : graph.keySet()) {
            for (String to : graph.get(v)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        // PriorityQueue всегда отдаёт наименьшую строку -> лексикографический порядок при равенстве
        PriorityQueue<String> queue = new PriorityQueue<>();
        for (String v : graph.keySet()) {
            if (inDegree.get(v) == 0) {
                queue.add(v); // вершины без входящих рёбер можно выводить первыми
            }
        }

        StringBuilder result = new StringBuilder();
        while (!queue.isEmpty()) {
            String v = queue.poll(); // самая "маленькая" из готовых вершин
            if (result.length() > 0) {
                result.append(" ");
            }
            result.append(v);
            // "удаляем" вершину v: у её соседей становится на одно входящее ребро меньше
            for (String to : graph.get(v)) {
                int degree = inDegree.get(to) - 1;
                inDegree.put(to, degree);
                if (degree == 0) {
                    queue.add(to); // все предки вершины уже выведены - она готова
                }
            }
        }
        return result.toString();
    }
}
