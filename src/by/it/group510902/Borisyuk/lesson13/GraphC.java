package by.it.group510902.Borisyuk.lesson13;
import java.util.*;

public class GraphC {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // если входных данных нет, завершаем работу программы
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        // исходный граф (прямые стрелки) и инвертированный граф (все стрелки развёрнуты в обратную сторону).
        Map<String, List<String>> graph = new TreeMap<>();
        Map<String, List<String>> reverseGraph = new TreeMap<>();
        // разбиваем входную строку по запятым на отдельные рёбра
        String[] edges = input.split(",");
        for (String edge : edges) {
            // убираем пробелы по краям и делим ребро по стрелке "->"
            String[] parts = edge.trim().split("->");
            if (parts.length == 2) {
                // извлекаем начальную (from) и конечную (to) вершины без лишних пробелов
                String from = parts[0].trim();
                String to = parts[1].trim();
                // регистрируем обе вершины в обоих графах, если они встречаются впервые
                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                reverseGraph.putIfAbsent(from, new ArrayList<>());
                reverseGraph.putIfAbsent(to, new ArrayList<>());
                // в исходный граф добавляем прямое ребро
                graph.get(from).add(to);
                // в инвертированный граф добавляем обратное ребро
                reverseGraph.get(to).add(from);
            }
        }

        // множество для отслеживания уже посещённых вершин при обходе
        Set<String> visited = new HashSet<>();
        // стек, в который вершины записываются в порядке завершения их обработки
        Deque<String> order = new ArrayDeque<>();
        // запускаем поиск в глубину по исходному графу,чтобы определить порядок выхода из вершин
        for (String vertex : graph.keySet()) {
            if (!visited.contains(vertex)) {
                dfs1(vertex, graph, visited, order);
            }
        }

        // очищаем список посещённых вершин перед вторым этапом обхода
        visited.clear();
        // достаём вершины из стека сверху вниз и обходим
        // инвертированный граф, каждый такой запуск собирает одну компоненту сильной связности
        // строго в порядке от истока к стоку
        while (!order.isEmpty()) {
            String vertex = order.pop();
            if (!visited.contains(vertex)) {
                // список для сбора всех вершин, входящих в текущую компоненту сильной связности
                List<String> component = new ArrayList<>();
                dfs2(vertex, reverseGraph, visited, component);

                // список для сбора всех вершин, входящих в текущую компоненту сильной связности
                Collections.sort(component);
                // склеиваем вершины компоненты в одну строку без пробелов и выводим с новой строки
                System.out.println(String.join("", component));
            }
        }
    }
    // первый обход в глубину (по исходному графу): заполняет стек order по времени выхода из вершин
    private static void dfs1(String current, Map<String, List<String>> graph,
                             Set<String> visited, Deque<String> order) {
        // помечаем текущую вершину как посещённую
        visited.add(current);
        // рекурсивно обходим всех непосещённых соседей
        for (String neighbor : graph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfs1(neighbor, graph, visited, order);
            }
        }
        // когда все исходящие пути из вершины пройдены, кладём её на вершину стека
        order.push(current);
    }
    // второй обход в глубину (по развёрнутому графу): собирает все вершины одной компоненты связности
    private static void dfs2(String current, Map<String, List<String>> reverseGraph,
                             Set<String> visited, List<String> component) {
        // помечаем текущую вершину как посещённую и добавляем её в текущую компоненту
        visited.add(current);
        component.add(current);
        // переходим ко всем непосещённым соседям по обратным рёбрам
        for (String neighbor : reverseGraph.get(current)) {
            if (!visited.contains(neighbor)) {
                dfs2(neighbor, reverseGraph, visited, component);
            }
        }
    }
}
