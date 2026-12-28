package by.it.group510901.derebchinskii.lesson13;

public class GraphA {
    public static void main(String[] args) {
        System.out.println(String.join(" ", DirectedGraph.read().topologicalOrder()));
    }
}
