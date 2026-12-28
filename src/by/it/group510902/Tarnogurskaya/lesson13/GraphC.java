package by.it.group510902.Tarnogurskaya.lesson13;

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

        // обычный граф
        Map<String, Set<String>> graph = new TreeMap<>();
        // перевернутый граф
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
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.computeIfAbsent(from, k -> new TreeSet<>()).add(to);
            graph.computeIfAbsent(to, k -> new TreeSet<>());

            reversed.computeIfAbsent(to, k -> new TreeSet<>()).add(from);
            reversed.computeIfAbsent(from, k -> new TreeSet<>());
        }

        // множество уже посещенных вершин
        Set<String> visited = new HashSet<>();
        // список вершин в порядке завершения их обхода
        List<String> finishOrder = new ArrayList<>();
        //обходим весь обычный граф в глубину, чтобы заполнить finishOrder
        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, finishOrder);
            }
        }

        visited.clear();
        // готовые компоненты сильной связности
        List<List<String>> components = new ArrayList<>();
        // обход по перевернутому графу
        for (int i = finishOrder.size() - 1; i >= 0; i--) {
            String vertex = finishOrder.get(i);
            if (!visited.contains(vertex)) {
                List<String> component = new ArrayList<>();
                // собираем все вершины, до которых можно дотянуться по развернутым стрелкам
                dfs2(vertex, reversed, visited, component);
                // сортируем вершины внутри найденной компоненты по алфавиту
                Collections.sort(component);
                components.add(component);
            }
        }

        // собираем итоговый вывод: каждая компонента с новой строки, без пробелов
        StringBuilder sb = new StringBuilder();
        for (List<String> comp : components) {
            for (String v : comp) {
                sb.append(v);
            }
            sb.append('\n');
        }
        System.out.print(sb);
    }

    private static void dfs1(String vertex, Map<String, Set<String>> graph,
                             Set<String> visited, List<String> finishOrder) {
        // помечаем текущую вершину как посещенную
        visited.add(vertex);
        // идем во всех непосещенных соседей по прямым стрелкам
        for (String next : graph.getOrDefault(vertex, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfs1(next, graph, visited, finishOrder);
            }
        }
        // идти больше некуда - записываем ее в finishOrder
        finishOrder.add(vertex);
    }

    private static void dfs2(String vertex, Map<String, Set<String>> reversed,
                             Set<String> visited, List<String> component) {
        // помечаем вершину как посещенную и сразу добавляем ее в текущую компоненту
        visited.add(vertex);
        component.add(vertex);
        // идем по развернутым стрелкам во всех непосещенных соседей
        for (String next : reversed.getOrDefault(vertex, Collections.emptySet())) {
            if (!visited.contains(next)) {
                dfs2(next, reversed, visited, component);
            }
        }
    }
}