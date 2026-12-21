package by.it.group510901.parkhomenko.lesson13;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class GraphC {

    // Кадр DFS хранит вершину и позицию в списке соседей.
    private record Frame(String vertex, Iterator<String> neighbors) { }

    // Первый DFS задаёт порядок завершения обхода вершин. Алгоритм состоит из двух обходов в глубину
    private static Deque<String> finishOrder(DirectedGraph graph) {
        //Создаём два стека и множество посещённых вершин
        Deque<String> order = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Deque<Frame> stack = new ArrayDeque<>();
        //Перебираем все вершины графа
        for (String vertex : graph.vertices()) {
            // Пропускаем уже посещённые вершины.
            if (!visited.add(vertex)) {
                continue;
            }
            //Помещаем текущую вершину и её соседей в рабочий стек
            stack.push(new Frame(vertex, graph.neighbors(vertex).iterator()));
            //9. Повторяем, пока рабочий стек не опустеет
            while (!stack.isEmpty()) {
                Frame frame = stack.peek();
                //Если соседей больше нет, переносим вершину в стек завершённых
                if (!frame.neighbors().hasNext()) {
                    order.push(stack.pop().vertex());
                    continue;
                }
                //Получаем следующего сосе
                String neighbor = frame.neighbors().next();
                //Если сосед ещё не посещён, добавляем его в рабочий стек
                if (visited.add(neighbor)) {
                    stack.push(new Frame(neighbor, graph.neighbors(neighbor).iterator()));
                }
            }
        }
        return order;
    }

    // Второй DFS собирает одну компоненту в обратном графе.
    private static List<String> collectComponent(DirectedGraph graph, String start, Set<String> visited) {
        List<String> component = new ArrayList<>();
        Deque<String> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            String vertex = stack.pop();
            component.add(vertex);
            for (String neighbor : graph.neighbors(vertex)) {
                if (visited.add(neighbor)) {
                    stack.push(neighbor);
                }
            }
        }
        // Сортируем вершины внутри компоненты.
        component.sort(String::compareTo);
        return component;
    }

    // Ищем компоненты сильной связности алгоритмом Косарайю.
    public static void main(String[] args) {
        DirectedGraph graph = DirectedGraph.read();
        DirectedGraph reversed = graph.reversed();
        Set<String> visited = new HashSet<>();
        for (String start : finishOrder(graph)) {
            // Каждая новая компонента выводится с отдельной строки.
            if (visited.add(start)) {
                System.out.println(String.join("", collectComponent(reversed, start, visited)));
            }
        }
    }
}
