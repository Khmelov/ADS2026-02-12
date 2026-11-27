package by.it.group551002.loiko.lesson13;

import java.util.*;

public class GraphC {

    private static Map<String, List<String>> adj;
    private static Map<String, List<String>> revAdj;
    private static Set<String> visited;
    private static List<String> order; // Порядок завершения для 1-го DFS

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) return;

        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;

        adj = new HashMap<>();
        revAdj = new HashMap<>();
        Set<String> allNodes = new HashSet<>();

        // Парсим строку. Обрати внимание: в примере нет пробелов вокруг "->"
        // Поэтому мы убираем все пробелы заранее
        input = input.replace(" ", "");

        String[] edges = input.split(",");
        for (String edge : edges) {
            if (edge.isEmpty()) continue;
            String[] parts = edge.split("->");
            String u = parts[0].trim();
            String v = parts[1].trim();

            adj.putIfAbsent(u, new ArrayList<>());
            adj.get(u).add(v);
            revAdj.putIfAbsent(v, new ArrayList<>());
            revAdj.get(v).add(u);

            allNodes.add(u);
            allNodes.add(v);
        }

        // Инициализируем для первого прохода
        visited = new HashSet<>();
        order = new ArrayList<>();

        // 1. Первый DFS (заполняем порядок завершения)
        // Важно: сортируем начальные вершины, чтобы результат был стабильным
        List<String> sortedNodes = new ArrayList<>(allNodes);
        Collections.sort(sortedNodes);

        for (String node : sortedNodes) {
            if (!visited.contains(node)) {
                dfs1(node);
            }
        }

        // 2. Второй DFS на транспонированном графе (в обратном порядке)
        visited.clear();
        List<Set<String>> components = new ArrayList<>();

        // Идем по стеку завершения с конца
        for (int i = order.size() - 1; i >= 0; i--) {
            String node = order.get(i);
            if (!visited.contains(node)) {
                // Используем TreeSet, чтобы вершины в компоненте автоматически
                // отсортировались по алфавиту
                Set<String> component = new TreeSet<>();
                dfs2(node, component);
                components.add(component);
            }
        }

        // 3. Вывод
        // В алгоритме Косараджу компоненты и так выходят в порядке от истоков к стокам,
        // но для надежности мы их просто выводим
        for (Set<String> comp : components) {
            StringBuilder sb = new StringBuilder();
            for (String s : comp) {
                sb.append(s);
            }
            System.out.println(sb.toString());
        }
    }

    // Первый DFS: просто обходим граф и запоминаем порядок завершения
    private static void dfs1(String u) {
        visited.add(u);
        List<String> neighbors = adj.getOrDefault(u, Collections.emptyList());
        for (String v : neighbors) {
            if (!visited.contains(v)) {
                dfs1(v);
            }
        }
        order.add(u); // Добавляем в конец, когда все потомки обработаны
    }

    // Второй DFS: собираем компоненту сильной связности
    private static void dfs2(String u, Set<String> component) {
        visited.add(u);
        component.add(u);
        List<String> neighbors = revAdj.getOrDefault(u, Collections.emptyList());
        for (String v : neighbors) {
            if (!visited.contains(v)) {
                dfs2(v, component);
            }
        }
    }
}