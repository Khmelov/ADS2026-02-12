package by.it.group510901.derebchinskii.lesson12;

import java.util.AbstractMap;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.NoSuchElementException;

public interface Navigation extends TreeMapOperations, NavigableMap<Integer, String> {
    @Override default java.util.Set<Entry<Integer, String>> entrySet() {
        return TreeMapOperations.super.entrySet();
    }

    @Override default java.util.Set<Integer> keySet() { return navigableKeySet(); }

    @Override default java.util.Collection<String> values() {
        return TreeMapOperations.super.values();
    }

    default MapRange bounds() { return MapRange.ALL; }

    @Override default boolean allows(int key) { return bounds().allows(key); }

    @Override default OrderedTree.Node firstNode() { return boundary(true); }

    private OrderedTree.Node boundary(boolean first) {
        MapRange range = bounds();
        boolean lowEnd = first != range.descending();
        OrderedTree.Node node;
        if (lowEnd) {
            node = range.low() == null ? OrderedTree.minimum(tree().root)
                    : tree().neighbor(range.low(), true, range.includeLow());
        } else {
            node = range.high() == null ? OrderedTree.maximum(tree().root)
                    : tree().neighbor(range.high(), false, range.includeHigh());
        }
        return node != null && allows(node.key) ? node : null;
    }

    private OrderedTree.Node relative(int key, boolean above, boolean inclusive) {
        boolean ascending = above != bounds().descending();
        OrderedTree.Node node = tree().neighbor(key, ascending, inclusive);
        if (node == null || allows(node.key)) return node;
        OrderedTree.Node edge = boundary(above);
        if (edge == null) return null;
        if (ascending ? edge.key > key : edge.key < key) return edge;
        return null;
    }

    @Override default OrderedTree.Node nextNode(int key) { return relative(key, true, false); }

    private Entry<Integer, String> snapshot(OrderedTree.Node node) {
        return node == null ? null : new AbstractMap.SimpleImmutableEntry<>(node.key, node.value);
    }

    @Override default Entry<Integer, String> firstEntry() { return snapshot(firstNode()); }
    @Override default Entry<Integer, String> lastEntry() { return snapshot(boundary(false)); }

    @Override default Integer firstKey() {
        OrderedTree.Node node = firstNode();
        if (node == null) throw new NoSuchElementException();
        return node.key;
    }

    @Override default Integer lastKey() {
        OrderedTree.Node node = boundary(false);
        if (node == null) throw new NoSuchElementException();
        return node.key;
    }

    @Override default Entry<Integer, String> lowerEntry(Integer key) { return snapshot(relative(key, false, false)); }
    @Override default Entry<Integer, String> floorEntry(Integer key) { return snapshot(relative(key, false, true)); }
    @Override default Entry<Integer, String> ceilingEntry(Integer key) { return snapshot(relative(key, true, true)); }
    @Override default Entry<Integer, String> higherEntry(Integer key) { return snapshot(relative(key, true, false)); }
    @Override default Integer lowerKey(Integer key) { return TreeMapOperations.keyOf(relative(key, false, false)); }
    @Override default Integer floorKey(Integer key) { return TreeMapOperations.keyOf(relative(key, false, true)); }
    @Override default Integer ceilingKey(Integer key) { return TreeMapOperations.keyOf(relative(key, true, true)); }
    @Override default Integer higherKey(Integer key) { return TreeMapOperations.keyOf(relative(key, true, false)); }
    @Override default Entry<Integer, String> pollFirstEntry() { return removeEntry(firstEntry()); }
    @Override default Entry<Integer, String> pollLastEntry() { return removeEntry(lastEntry()); }

    private Entry<Integer, String> removeEntry(Entry<Integer, String> entry) {
        if (entry != null) remove(entry.getKey());
        return entry;
    }

    @Override default Comparator<? super Integer> comparator() {
        return bounds().descending() ? Comparator.reverseOrder() : null;
    }

    @Override default NavigableMap<Integer, String> descendingMap() {
        MapRange r = bounds();
        return new TreeMapView(tree(), new MapRange(r.low(), r.includeLow(), r.high(), r.includeHigh(), !r.descending()));
    }

    @Override default NavigableMap<Integer, String> headMap(Integer to) { return headMap(to, false); }
    @Override default NavigableMap<Integer, String> tailMap(Integer from) { return tailMap(from, true); }
    @Override default NavigableMap<Integer, String> subMap(Integer from, Integer to) { return subMap(from, true, to, false); }

    @Override default NavigableMap<Integer, String> headMap(Integer to, boolean inclusive) {
        MapRange r = bounds();
        r.checkEndpoint(to, inclusive);
        return r.descending()
                ? view(to, inclusive, r.high(), r.includeHigh())
                : view(r.low(), r.includeLow(), to, inclusive);
    }

    @Override default NavigableMap<Integer, String> tailMap(Integer from, boolean inclusive) {
        MapRange r = bounds();
        r.checkEndpoint(from, inclusive);
        return r.descending()
                ? view(r.low(), r.includeLow(), from, inclusive)
                : view(from, inclusive, r.high(), r.includeHigh());
    }

    @Override default NavigableMap<Integer, String> subMap(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        MapRange r = bounds();
        r.checkEndpoint(from, includeFrom);
        r.checkEndpoint(to, includeTo);
        return r.descending() ? view(to, includeTo, from, includeFrom) : view(from, includeFrom, to, includeTo);
    }

    private NavigableMap<Integer, String> view(Integer low, boolean includeLow, Integer high, boolean includeHigh) {
        return new TreeMapView(tree(), new MapRange(low, includeLow, high, includeHigh, bounds().descending()));
    }

    @Override default NavigableSet<Integer> navigableKeySet() { return new TreeKeys(this); }
    @Override default NavigableSet<Integer> descendingKeySet() { return new TreeKeys(descendingMap()); }
}
