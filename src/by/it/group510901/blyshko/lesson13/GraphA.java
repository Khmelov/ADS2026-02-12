package by.it.group510901.blyshko.lesson13;

import java.io.IOException;
import java.util.List;

public class GraphA {
    public static void main(String[] args) throws IOException {
        DirectedGraph graph = DirectedGraph.read();
        List<String> order = graph.topologicalOrder();
        if (order.size() != graph.edges.size()) {
            throw new IllegalArgumentException("A cyclic graph has no topological order");
        }
        System.out.println(String.join(" ", order));
    }
}
