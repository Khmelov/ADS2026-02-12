package by.it.group510901.dezinskaaa.lesson02.lesson13;

import java.util.*;
//вывод компонент связнст
public class GraphC {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextLine()) return; //пустой ввод — выходим
        String line = sc.nextLine().trim(); //читаем строку вида "A->B, B->C"

        // Исходный граф и транспонированный граф
        Map<String, List<String>> graph = new HashMap<>(); //from -> [to...]
        Map<String, List<String>> transposed = new HashMap<>(); //to -> [from...] (стрелки развернуты)
        Set<String> vertices = new HashSet<>(); //все вершины

        // Парсим строку
        if (!line.isEmpty()) {
            String[] edges = line.split(","); //разбиваем по запятой на рёбра
            for (String edge : edges) {
                String[] parts = edge.split("->"); //ребро "A->B"
                if (parts.length != 2) continue; //кривое ребро — пропуск

                String from = parts[0].trim();
                String to = parts[1].trim();

                vertices.add(from); //добав вершины в множ
                vertices.add(to);

                graph.computeIfAbsent(from, k -> new ArrayList<>()).add(to); //from -> to
                graph.putIfAbsent(to, new ArrayList<>());

                transposed.computeIfAbsent(to, k -> new ArrayList<>()).add(from); //to -> from (развернули)
                transposed.putIfAbsent(from, new ArrayList<>());
            }
        }

        // 1-й проход DFS: заполняем стек порядком завершения
        Set<String> visited = new HashSet<>(); //верш, которые уже обошли
        Stack<String> stack = new Stack<>(); //сюда кладем при выходе из верш

        for (String v : vertices) { //граф может быть несвязным — из кажд верш
            if (!visited.contains(v)) {
                dfs1(v, graph, visited, stack);
            }
        }

        // 2-й проход DFS: по транспонированному графу
        visited.clear(); //обнуляем посещ для второго прохода
        List<List<String>> components = new ArrayList<>(); //список компонент

        while (!stack.isEmpty()) {
            String v = stack.pop(); //берем последн заверш верш
            if (!visited.contains(v)) {
                List<String> component = new ArrayList<>(); //одна компонента
                dfs2(v, transposed, visited, component); //собираем все верш компоненты
                // Сортируем вершины внутри компоненты по алфавиту
                Collections.sort(component);
                components.add(component);
            }
        }

        // Вывод результата
        for (List<String> comp : components) {
            // Склеиваем вершины без пробелов
            StringBuilder sb = new StringBuilder();
            for (String vertex : comp) {
                sb.append(vertex);
            }
            System.out.println(sb.toString());
        }
    }

    // Первый обход в глубину (исходный граф)
    private static void dfs1(String v, Map<String, List<String>> graph, Set<String> visited, Stack<String> stack) {
        visited.add(v); //помечаем посещ
        List<String> neighbors = graph.get(v);
        if (neighbors != null) {
            for (String next : neighbors) { //идем по всем соседям
                if (!visited.contains(next)) {
                    dfs1(next, graph, visited, stack);
                }
            }
        }
        stack.push(v); //кладем в стек при выходе (все соседи обработаны)
    }

    // Второй обход в глубину (транспонированный граф)
    private static void dfs2(String v, Map<String, List<String>> graph, Set<String> visited, List<String> component) {
        visited.add(v); //помечаем посещ
        component.add(v); //добав в текущ компоненту
        List<String> neighbors = graph.get(v);
        if (neighbors != null) {
            for (String next : neighbors) { //идем по всем соседям
                if (!visited.contains(next)) {
                    dfs2(next, graph, visited, component);
                }
            }
        }
    }
}