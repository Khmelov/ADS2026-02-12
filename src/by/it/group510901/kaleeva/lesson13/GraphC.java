package by.it.group510901.kaleeva.lesson13;

import java.util.*;

public class GraphC {

    // Поля: обычный граф, развёрнутый граф (все стрелки наоборот), множество посещённых вершин и стек порядка выхода.
    private static Map<String, List<String>> graph;
    private static Map<String, List<String>> reversedGraph;
    private static Set<String> visited;
    private static Stack<String> orderStack;

    public static void main(String[] args) {
        // Инициализируем структуры заново при каждом запуске, чтобы не оставался мусор от предыдущих тестов.
        graph = new HashMap<>();
        reversedGraph = new HashMap<>();
        visited = new HashSet<>();
        orderStack = new Stack<>();

        // Считываем строку графа и одновременно строим обычный и перевёрнутый графы.
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            reversedGraph.putIfAbsent(from, new ArrayList<>());
            reversedGraph.putIfAbsent(to, new ArrayList<>());

            graph.get(from).add(to);
            reversedGraph.get(to).add(from); // Записываем ребро в обратную сторону
        }

        // Первый проход DFS: обходим обычный граф и запоминаем порядок выхода вершин в стек (исток окажется сверху).
        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfsFirst(vertex);
            }
        }

        // Очищаем список посещённых для второго прохода и готовим список для компонент.
        visited.clear();
        List<List<String>> components = new ArrayList<>();

        // Второй проход DFS: достаём вершины из стека и собираем компоненты на развёрнутом графе.
        while (!orderStack.isEmpty()) {
            String vertex = orderStack.pop();
            if (!visited.contains(vertex)) {
                List<String> component = new ArrayList<>();
                dfsSecond(vertex, component);
                Collections.sort(component); // Сортируем вершины внутри компоненты по алфавиту
                components.add(component);
            }
        }

        // Печатаем каждую компоненту с новой строки без пробелов.
        for (List<String> component : components) {
            System.out.println(String.join("", component));
        }
    }

    // Первый обход: просто идём по соседям и на выходе кладём вершину в стек.
    private static void dfsFirst(String current) {
        visited.add(current);
        for (String neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsFirst(neighbor);
            }
        }
        orderStack.push(current);
    }

    // Второй обход: собираем все достижимые вершины в перевёрнутом графе в одну компоненту.
    private static void dfsSecond(String current, List<String> component) {
        visited.add(current);
        component.add(current);
        for (String neighbor : reversedGraph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfsSecond(neighbor, component);
            }
        }
    }
}