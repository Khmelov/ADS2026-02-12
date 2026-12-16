package by.it.group510902.shimul.lesson13;
import java.util.*;

public class GraphA {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();


        Map<String, List<String>> adj = new HashMap<>();
        Map<String, Integer> inDegree = new HashMap<>();
        Set<String> vertices = new TreeSet<>();


        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            if (parts.length != 2) continue;
            String u = parts[0].trim();
            String v = parts[1].trim();

            vertices.add(u);
            vertices.add(v);

            adj.computeIfAbsent(u, k -> new ArrayList<>()).add(v);
            inDegree.put(v, inDegree.getOrDefault(v, 0) + 1);
            inDegree.putIfAbsent(u, 0);
        }

        // Убедимся
        for (String v : vertices) {
            inDegree.putIfAbsent(v, 0);
        }


        PriorityQueue<String> pq = new PriorityQueue<>();
        for (String v : vertices) {
            if (inDegree.get(v) == 0) { //добавка с приоритетом вершины
                pq.add(v);
            }
        }

        List<String> topologicalOrder = new ArrayList<>();
        while (!pq.isEmpty()) {
            String u = pq.poll(); //извлекает и удаляет из очереди
            topologicalOrder.add(u);

            if (adj.containsKey(u)) {
                for (String neighbor : adj.get(u)) {
                    inDegree.put(neighbor, inDegree.get(neighbor) - 1);
                    if (inDegree.get(neighbor) == 0) {
                        pq.add(neighbor);
                    }
                }
            }
        }

        // Вывод результата
        System.out.println(String.join(" ", topologicalOrder));
    }}