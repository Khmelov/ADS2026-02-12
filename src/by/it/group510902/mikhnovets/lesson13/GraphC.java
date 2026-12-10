package by.it.group510902.mikhnovets.lesson13;

import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String line = scanner.nextLine();

        Map<String, Set<String>> graph = new TreeMap<>();
        Map<String, Set<String>> reversed = new TreeMap<>();
        for (String edge : line.split(",")) {
            String[] parts = edge.split("->");
            if (parts.length != 2) {
                continue;
            }
            String from = parts[0].trim();
            String to = parts[1].trim();
            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());
            reversed.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            reversed.computeIfAbsent(from, k -> new TreeSet<>());
        }

        Set<String> visited = new HashSet<>();
        Deque<String> finishOrder = new ArrayDeque<>(); //стек порядка завершения
        for (String v : graph.keySet()) { //перебор вершин по алфавиту
            if (!visited.contains(v)) {
                dfsOrder(v, graph, visited, finishOrder);
            }
        }

        visited.clear();
        Map<String, Integer> componentOf = new HashMap<>(); //вершина - номер компоненты
        List<String> names = new ArrayList<>();
        while (!finishOrder.isEmpty()) {
            String v = finishOrder.pop();
            if (!visited.contains(v)) {
                TreeSet<String> component = new TreeSet<>();
                dfsCollect(v, reversed, visited, component); //второй дфс
                for (String u : component) {
                    componentOf.put(u, names.size());
                }
                names.add(String.join("", component));//имя компоненты в список
            }
        }

        int n = names.size(); //число компонент
        List<Set<Integer>> condensed = new ArrayList<>();//список смежности конденсации
        for (int i = 0; i < n; i++) {
            condensed.add(new HashSet<>());
        }
        int[] inDegree = new int[n];
        for (String from : graph.keySet()) {
            for (String to : graph.get(from)) {
                int a = componentOf.get(from); //номер компоненты начала
                int b = componentOf.get(to);
                if (a != b && condensed.get(a).add(b)) { //вн стрелки в конденсацию не входят
                    inDegree[b]++;
                }
            }
        }

        PriorityQueue<Integer> ready = new PriorityQueue<>(
                (x, y) -> names.get(x).compareTo(names.get(y))); //сравниваем по именам
        for (int i = 0; i < n; i++) { //ищем истоки
            if (inDegree[i] == 0) {
                ready.add(i);
            }
        }
        StringBuilder sb = new StringBuilder();
        while (!ready.isEmpty()) {
            int c = ready.poll();
            sb.append(names.get(c)).append('\n');
            for (int next : condensed.get(c)) {
                inDegree[next]--;
                if (inDegree[next] == 0) {
                    ready.add(next);
                }
            }
        }
        System.out.print(sb);
    }

    private static void dfsOrder(String v, Map<String, Set<String>> graph,
                                 Set<String> visited, Deque<String> finishOrder) {
        visited.add(v);
        for (String to : graph.get(v)) {
            if (!visited.contains(to)) {
                dfsOrder(to, graph, visited, finishOrder);
            }
        }
        finishOrder.push(v);
    }

    private static void dfsCollect(String v, Map<String, Set<String>> reversed,
                                   Set<String> visited, Set<String> component) {
        visited.add(v);
        component.add(v);
        for (String to : reversed.get(v)) {
            if (!visited.contains(to)) {
                dfsCollect(to, reversed, visited, component);
            }
        }
    }
}