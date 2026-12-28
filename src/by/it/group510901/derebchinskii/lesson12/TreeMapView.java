package by.it.group510901.derebchinskii.lesson12;

final class TreeMapView implements Navigation {
    private final OrderedTree tree;
    private final MapRange bounds;

    TreeMapView(OrderedTree tree, MapRange bounds) {
        this.tree = tree;
        this.bounds = bounds;
    }

    @Override public OrderedTree tree() { return tree; }
    @Override public MapRange bounds() { return bounds; }

    @Override public int size() {
        int count = 0;
        for (OrderedTree.Node node = firstNode(); node != null; node = nextNode(node.key)) count++;
        return count;
    }

    @Override public void clear() {
        var entries = entrySet().iterator();
        while (entries.hasNext()) {
            entries.next();
            entries.remove();
        }
    }

    @Override public String toString() { return format(); }
    @Override public boolean equals(Object other) { return sameEntries(other); }
    @Override public int hashCode() { return entrySet().hashCode(); }
}
