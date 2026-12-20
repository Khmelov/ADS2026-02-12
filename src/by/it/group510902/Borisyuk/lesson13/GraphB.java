package by.it.group510902.Borisyuk.lesson13;
import java.util.*;
public class GraphB {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // если входных данных нет, завершаем работу программы
        if (!scanner.hasNextLine()) {
            return;
        }
        String input = scanner.nextLine();

        // список смежности для хранения орграфа
        Map<String, List<String>> graph = new HashMap<>();
        // разбиваем входную строку по запятым, получая массив отдельных рёбер
        String[] edges = input.split(",");
        for (String edge : edges) {
            // убираем пробелы по краям и делим ребро на две части по стрелке "->"
            String[] parts = edge.trim().split("->");
            if (parts.length == 2) {
                // извлекаем начальную и конечную вершины без лишних пробелов
                String from = parts[0].trim();
                String to = parts[1].trim();
                // регистрируем обе вершины в графе, если они встречаются впервые
                graph.putIfAbsent(from, new ArrayList<>());
                graph.putIfAbsent(to, new ArrayList<>());
                // добавляем направленное ребро из вершины from в вершину to
                graph.get(from).add(to);
            }
        }

        // состояния вершин: 0 (белый) - не посещена, 1 (серый) - в процессе обхода, 2 (черный) - полностью проверена
        Map<String, Integer> state = new HashMap<>();
        boolean hasCycle = false;
        // перебираем все вершины графа
        for (String vertex : graph.keySet()) {
            // если вершина ещё не посещена, запускаем из неё поиск в глубину
            if (state.getOrDefault(vertex, 0) == 0) {
                if (dfs(vertex, graph, state)) {
                    // если найден хотя бы один цикл, запоминаем это и прерываем дальнейший поиск
                    hasCycle = true;
                    break;
                }
            }
        }
        // выводим yes, если цикл обнаружен, или no, если граф ациклический
        System.out.println(hasCycle ? "yes" : "no");
    }

    private static boolean dfs(String current, Map<String, List<String>> graph, Map<String, Integer> state) {
        // помечаем вершину как "в процессе обхода" (серый цвет)
        state.put(current, 1);
        // проходим по всем соседним вершинам, в которые ведут стрелки из текущей вершины
        for (String neighbor : graph.get(current)) {
            int neighborState = state.getOrDefault(neighbor, 0);
            if (neighborState == 1) {
                // нашли ребро в вершину, из которой ещё не вышли — это цикл
                return true;
            }
            if (neighborState == 0) {
                // если сосед ещё не посещён (белый), рекурсивно запускаем обход из него
                if (dfs(neighbor, graph, state)) {
                    return true;
                }
            }
        }

        // помечаем вершину как полностью проверенную (чёрный цвет)
        state.put(current, 2);
        return false;
    }
}
