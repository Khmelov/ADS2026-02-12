package by.it.group510901.kaleeva.lesson13;

import java.util.*;

public class GraphB {

    // Поля: граф в виде списка смежности и карта цветов вершин (0 - белая, 1 - серая, 2 - чёрная).
    private static Map<String, List<String>> graph;
    private static Map<String, Integer> colors;

    public static void main(String[] args) {
        // Очищаем коллекции перед каждым запуском, чтобы автотесты не смешивали данные разных графов.
        graph = new HashMap<>();
        colors = new HashMap<>();

        // Считываем строку графа и заполняем список смежности.
        Scanner scanner = new Scanner(System.in);
        String input = scanner.nextLine();

        String[] edges = input.split(",");
        for (String edge : edges) {
            String[] parts = edge.trim().split("->");
            String from = parts[0].trim();
            String to = parts[1].trim();

            graph.putIfAbsent(from, new ArrayList<>());
            graph.putIfAbsent(to, new ArrayList<>());
            colors.putIfAbsent(from, 0);
            colors.putIfAbsent(to, 0);

            graph.get(from).add(to);
        }

        // Запускаем поиск в глубину из каждой непосещённой вершины; если нашли цикл — сразу пишем yes и выходим.
        for (String vertex : graph.keySet()) {
            if (colors.get(vertex) == 0) {
                if (hasCycle(vertex)) {
                    System.out.println("yes");
                    return;
                }
            }
        }

        // Если обошли весь граф и ни разу не наткнулись на серую вершину — циклов нет.
        System.out.println("no");
    }

    // Рекурсивный обход в глубину: красим вершину в серый (1), проверяем соседей, на выходе красим в чёрный (2).
    private static boolean hasCycle(String current) {
        colors.put(current, 1);

        for (String neighbor : graph.get(current)) {
            int color = colors.get(neighbor);
            if (color == 1) {
                return true; // Попали в вершину, из которой ещё не вышли — это цикл!
            }
            if (color == 0 && hasCycle(neighbor)) {
                return true;
            }
        }

        colors.put(current, 2);
        return false;
    }
}