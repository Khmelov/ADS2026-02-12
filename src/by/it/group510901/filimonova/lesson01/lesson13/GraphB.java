package by.it.group510901.filimonova.lesson01.lesson13;

import java.util.ArrayDeque;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.TreeSet;

// Проверка орграфа на наличие циклов.
// Ввод:  1 -> 2, 1 -> 3, 2 -> 3
// Вывод: no
public class GraphB {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = "";
        if (scanner.hasNextLine()) {
            line = scanner.nextLine();
        }
        TreeMap<String, TreeSet<String>> graph = readGraph(line);
        if (hasCycle(graph)) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }

    // Превращает строку "A -> B, B -> C" в список смежности (как в GraphA)
    static TreeMap<String, TreeSet<String>> readGraph(String line) {
        TreeMap<String, TreeSet<String>> graph = new TreeMap<>();
        String[] edges = line.split(",");
        for (String edge : edges) {
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            if (!graph.containsKey(from)) {
                graph.put(from, new TreeSet<>());
            }
            if (!graph.containsKey(to)) {
                graph.put(to, new TreeSet<>());
            }
            graph.get(from).add(to); // повторное ребро TreeSet просто проигнорирует
        }
        return graph;
    }

    // Идея (алгоритм Кана): удаляем вершины без входящих рёбер, пока можем.
    // Если удалить удалось не все вершины - оставшиеся "держат" друг друга, значит есть цикл.
    static boolean hasCycle(TreeMap<String, TreeSet<String>> graph) {
        // считаем входящие рёбра для каждой вершины
        TreeMap<String, Integer> inDegree = new TreeMap<>();
        for (String v : graph.keySet()) {
            inDegree.put(v, 0);
        }
        for (String v : graph.keySet()) {
            for (String to : graph.get(v)) {
                inDegree.put(to, inDegree.get(to) + 1);
            }
        }

        // здесь порядок не важен, поэтому хватает обычной очереди
        ArrayDeque<String> queue = new ArrayDeque<>();
        for (String v : graph.keySet()) {
            if (inDegree.get(v) == 0) {
                queue.add(v);
            }
        }

        int removed = 0; // сколько вершин удалось "удалить"
        while (!queue.isEmpty()) {
            String v = queue.poll();
            removed++;
            for (String to : graph.get(v)) {
                int degree = inDegree.get(to) - 1;
                inDegree.put(to, degree);
                if (degree == 0) {
                    queue.add(to);
                }
            }
        }
        // вершины на цикле никогда не получат 0 входящих рёбер (петля A -> A тоже)
        return removed < graph.size();
    }
}
