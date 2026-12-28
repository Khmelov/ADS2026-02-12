package by.it.group510901.parkhomenko.lesson13;

public class GraphB {

    // Ищем цикл с помощью алгоритма Кана.
    public static void main(String[] args) {
        DirectedGraph graph = DirectedGraph.read();
        // Если обработаны не все вершины, есть цикл.
        boolean hasCycle = graph.topologicalOrder().size() < graph.size();
        System.out.println(hasCycle ? "yes" : "no");
    }
}
