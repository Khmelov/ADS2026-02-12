package by.it.group510901.blyshko.lesson13;

import java.io.IOException;

public class GraphB {
    public static void main(String[] args) throws IOException {
        DirectedGraph graph = DirectedGraph.read();
        System.out.println(graph.topologicalOrder().size() == graph.edges.size() ? "no" : "yes");
    }
}
