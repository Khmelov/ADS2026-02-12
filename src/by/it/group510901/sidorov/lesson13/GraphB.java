package by.it.group510901.sidorov.lesson13;

import java.util.*;

public class GraphB {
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

        Queue<String> zeroInDegree = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                zeroInDegree.add(entry.getKey());
            }
        }

        int processedCount = 0;

        while (!zeroInDegree.isEmpty()) {
            String u = zeroInDegree.poll();
            processedCount++;

            if (adjList.containsKey(u)) {
                for (String v : adjList.get(u)) {
                    inDegree.put(v, inDegree.get(v) - 1);
                    if (inDegree.get(v) == 0) {
                        zeroInDegree.add(v);
                    }
                }
            }
        }

        if (processedCount < allNodes.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}
