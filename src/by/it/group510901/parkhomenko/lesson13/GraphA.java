package by.it.group510901.parkhomenko.lesson13;

import java.util.List;

public class GraphA {

    // Выводим вершины в топологическом порядке.
    public static void main(String[] args) {
        DirectedGraph graph = DirectedGraph.read();
        List<String> order = graph.topologicalOrder();
        // При цикле полный порядок невозможен.
        if (order.size() == graph.size()) {
            System.out.println(String.join(" ", order));
        }
    }
}
