package by.it.group510901.krot.lesson13;


import java.util.*;

public class GraphC {

    // Исходный граф
    static Map<String, List<String>> graph = new HashMap<>();

    // Транспонированный граф
    static Map<String, List<String>> reversedGraph = new HashMap<>();

    // Посещённые вершины
    static Set<String> visited = new HashSet<>();

    // Порядок завершения обработки вершин
    static Deque<String> stack = new ArrayDeque<>();

    // Первый обход DFS
    static void dfs1(String vertex) {
        visited.add(vertex);

        for (String neighbor : graph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor);
            }
        }

        stack.push(vertex);
    }

    // Второй обход DFS
    static void dfs2(String vertex, List<String> component) {
        visited.add(vertex);
        component.add(vertex);

        for (String neighbor : reversedGraph.get(vertex)) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, component);
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        String[] edges = input.split(",");

        // Построение двух графов
        for (String edge : edges) {
            String[] vertices = edge.split("->");

            String from = vertices[0].trim();
            String to = vertices[1].trim();

            // Исходный граф
            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            graph.get(from).add(to);

            // Транспонированный граф
            reversedGraph.putIfAbsent(from, new ArrayList<>());
            reversedGraph.putIfAbsent(to, new ArrayList<>());
            reversedGraph.get(to).add(from);
        }

        // Первый обход DFS
        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex);
            }
        }

        // Очищаем множество посещённых вершин
        visited.clear();

        // Второй обход DFS
        while (!stack.isEmpty()) {
            String vertex = stack.pop();

            if (!visited.contains(vertex)) {
                List<String> component = new ArrayList<>();

                dfs2(vertex, component);

                // Лексикографическая сортировка
                Collections.sort(component);

                // Вывод без пробелов
                System.out.println(String.join("", component));
            }
        }
    }
}

