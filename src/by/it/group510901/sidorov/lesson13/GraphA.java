package by.it.group510901.sidorov.lesson13;

import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        Map<String, List<String>> adjList = new HashMap<>(); // Список смежности
        Map<String, Integer> inDegree = new HashMap<>(); // Степень входа
        Set<String> allNodes = new TreeSet<>(); // Все уникальные вершины

        // Заполнение коллекций
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            allNodes.add(u);
            allNodes.add(v);

            adjList.putIfAbsent(u, new ArrayList<>());
            adjList.get(u).add(v);

            inDegree.put(v, inDegree.getOrDefault(v, 0) + 1);
            inDegree.putIfAbsent(u, 0);
        }

        TreeSet<String> zeroInDegree = new TreeSet<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                zeroInDegree.add(entry.getKey());
            }
        }

        List<String> topoOrder = new ArrayList<>();

        while (!zeroInDegree.isEmpty()) {
            String u = zeroInDegree.pollFirst();
            topoOrder.add(u);

            if (adjList.containsKey(u)) {
                for (String v : adjList.get(u)) {
                    inDegree.put(v, inDegree.get(v) - 1);
                    if (inDegree.get(v) == 0) {
                        zeroInDegree.add(v);
                    }
                }
            }
        }

        System.out.println(String.join(" ", topoOrder));
    }
}
