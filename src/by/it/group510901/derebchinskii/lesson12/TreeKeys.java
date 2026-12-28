package by.it.group510901.derebchinskii.lesson12;

import java.util.AbstractSet;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.SortedSet;

final class TreeKeys extends AbstractSet<Integer> implements NavigableSet<Integer> {
    private final NavigableMap<Integer, String> map;

    TreeKeys(NavigableMap<Integer, String> map) { this.map = map; }

    @Override public int size() { return map.size(); }
    @Override public boolean contains(Object key) { return map.containsKey(key); }
    @Override public void clear() { map.clear(); }
    @Override public boolean remove(Object key) {
        if (!map.containsKey(key)) return false;
        map.remove(key);
        return true;
    }

    @Override public Iterator<Integer> iterator() {
        Iterator<Map.Entry<Integer, String>> entries = map.entrySet().iterator();
        return new Iterator<>() {
            public boolean hasNext() { return entries.hasNext(); }
            public Integer next() { return entries.next().getKey(); }
            public void remove() { entries.remove(); }
        };
    }

    @Override public Iterator<Integer> descendingIterator() { return descendingSet().iterator(); }
    @Override public Comparator<? super Integer> comparator() { return map.comparator(); }
    @Override public Integer first() { return map.firstKey(); }
    @Override public Integer last() { return map.lastKey(); }
    @Override public Integer lower(Integer key) { return map.lowerKey(key); }
    @Override public Integer floor(Integer key) { return map.floorKey(key); }
    @Override public Integer ceiling(Integer key) { return map.ceilingKey(key); }
    @Override public Integer higher(Integer key) { return map.higherKey(key); }

    private Integer key(Map.Entry<Integer, String> entry) { return entry == null ? null : entry.getKey(); }
    @Override public Integer pollFirst() { return key(map.pollFirstEntry()); }
    @Override public Integer pollLast() { return key(map.pollLastEntry()); }
    @Override public NavigableSet<Integer> descendingSet() { return new TreeKeys(map.descendingMap()); }

    @Override public NavigableSet<Integer> subSet(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        return new TreeKeys(map.subMap(from, includeFrom, to, includeTo));
    }
    @Override public NavigableSet<Integer> headSet(Integer to, boolean inclusive) { return new TreeKeys(map.headMap(to, inclusive)); }
    @Override public NavigableSet<Integer> tailSet(Integer from, boolean inclusive) { return new TreeKeys(map.tailMap(from, inclusive)); }
    @Override public SortedSet<Integer> subSet(Integer from, Integer to) { return subSet(from, true, to, false); }
    @Override public SortedSet<Integer> headSet(Integer to) { return headSet(to, false); }
    @Override public SortedSet<Integer> tailSet(Integer from) { return tailSet(from, true); }
}
