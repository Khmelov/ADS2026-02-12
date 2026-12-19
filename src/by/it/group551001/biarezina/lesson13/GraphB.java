package by.it.group551001.biarezina.lesson13;

//Создайте класс GraphB в методе main которого считывается строка структуры орграфа вида:
//1 -> 2, 1 -> 3, 2 -> 3
//
//Затем в консоль выводится фраза о наличии циклов.
//Возможные варианты yes и no.
//Для указанного примера будет такой вывод:
//no

import java.util.*;

public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Set<String> allNodes = new HashSet<>();

        // Парсим входную строку вида: 1 -> 2, 1 -> 3, 2 -> 3
        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            allNodes.add(u);
            allNodes.add(v);

            adj.putIfAbsent(u, new ArrayList<>());
            adj.get(u).add(v);
        }

        // Инициализируем степень входа (in-degree) для всех вершин
        for (String node : allNodes) {
            inDegree.put(node, 0);
        }

        // Подсчитываем входящие степени
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            for (String neighbor : entry.getValue()) {
                inDegree.put(neighbor, inDegree.get(neighbor) + 1);
            }
        }

        // Используем алгоритм Кана: добавляем вершины с нулевой входящей степенью
        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) {
                queue.add(entry.getKey());
            }
        }

        int processedCount = 0;
        while (!queue.isEmpty()) {
            String u = queue.poll();
            processedCount++;

            if (adj.containsKey(u)) {
                for (String v : adj.get(u)) {
                    inDegree.put(v, inDegree.get(v) - 1);
                    if (inDegree.get(v) == 0) {
                        queue.add(v);
                    }
                }
            }
        }

        // Если количество обработанных вершин меньше общего числа вершин, значит, есть цикл
        if (processedCount < allNodes.size()) {
            System.out.println("yes");
        } else {
            System.out.println("no");
        }
    }
}