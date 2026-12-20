package by.it.group510901.dremluk.lesson13;

import java.util.*;

public class GraphC {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            return;
        }

        Map<String, Set<String>> graph = new TreeMap<>();

        // Обратный граф
        Map<String, Set<String>> reversed = new TreeMap<>();
        String[] edges = input.split("\\s*,\\s*");

        for (String edge : edges) {
            if (edge.isEmpty()) {
                continue;
            }

            String[] parts = edge.split("\\s*->\\s*");

            if (parts.length != 2) {
                continue;
            }

            // Начальная и конечная вершины
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());

            // В обратном графе добавляем развёрнутое ребро to -> from
            reversed.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            // Гарантируем, что вершина from есть в обратном графе
            reversed.computeIfAbsent(from, k -> new TreeSet<>());
        }

        // Множество посещённых вершин
        Set<String> visited = new HashSet<>();

        // Порядок завершения обхода(пост-обход)
        List<String> finishOrder = new ArrayList<>();
        //  идем чтобы получить порядок завершения вершин
        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, finishOrder);
            }
        }

        visited.clear();

        // Сюда будем собирать все компоненты сильной связности
        List<List<String>> components = new ArrayList<>();

        // ВТОРОЙ ПРОХОД
        for (int i = finishOrder.size() - 1; i >= 0; i--) {
            String vertex = finishOrder.get(i);

            // Если вершина ещё не в какой-либо компоненте
            if (!visited.contains(vertex)) {
                // Собираем новую компоненту
                List<String> component = new ArrayList<>();
                dfs2(vertex, reversed, visited, component);
                //  по алфавиту
                Collections.sort(component);
                //  в общий список
                components.add(component);
            }
        }

        // Собираем вывод
        StringBuilder sb = new StringBuilder();
        for (List<String> comp : components) {
            // По каждой вершине компоненты
            for (String v : comp) {
                sb.append(v); // дописываем вершину без пробела
            }
            sb.append('\n'); // компонента с новой строки
        }

        // Печатаем результат
        System.out.print(sb);
    }

    // Первый обход пост-обход
    private static void dfs1(String vertex, Map<String, Set<String>> graph,
                             Set<String> visited, List<String> finishOrder) {
        // Отмечаем вершину посещённой
        visited.add(vertex);

        // Обходим всех соседей
        for (String next : graph.getOrDefault(vertex, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfs1(next, graph, visited, finishOrder);
            }
        }

        // вершину В КОНЦЕ
        finishOrder.add(vertex);
    }
    // собираем одну компоненту сильной связности
    private static void dfs2(String vertex, Map<String, Set<String>> reversed,
                             Set<String> visited, List<String> component) {
        // Отмечаем вершину посещённой
        visited.add(vertex);
        // Сразу добавляем её в текущую компоненту
        component.add(vertex);

        // Обходим соседей в обратном графе
        for (String next : reversed.getOrDefault(vertex, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfs2(next, reversed, visited, component);
            }
        }
    }
}