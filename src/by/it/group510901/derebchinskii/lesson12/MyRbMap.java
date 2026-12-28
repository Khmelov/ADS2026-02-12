package by.it.group510901.derebchinskii.lesson12;

public class MyRbMap implements Navigation {
    private final RedBlackTree tree = new RedBlackTree();

    @Override public OrderedTree tree() { return tree; }
    @Override public String toString() { return format(); }
    @Override public boolean equals(Object other) { return sameEntries(other); }
    @Override public int hashCode() { return entrySet().hashCode(); }
}
