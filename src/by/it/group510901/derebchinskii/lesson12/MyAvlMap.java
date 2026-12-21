package by.it.group510901.derebchinskii.lesson12;

public class MyAvlMap implements TreeMapOperations {
    private final AvlTree tree = new AvlTree();

    @Override public OrderedTree tree() { return tree; }
    @Override public String toString() { return format(); }
    @Override public boolean equals(Object other) { return sameEntries(other); }
    @Override public int hashCode() { return entrySet().hashCode(); }
}
