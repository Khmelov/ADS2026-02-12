package lesson12;

import java.util.*;

public class MySplayMap implements NavigableMap<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right, parent;
        Node(int key, String value, Node parent) { this.key = key; this.value = value; this.parent = parent; }
    }
    private Node root;
    private int count;
    private void rotate(Node x) {
        Node p = x.parent, g = p.parent;
        if (p.left == x) {
            p.left = x.right;
            if (p.left != null) p.left.parent = p;
            x.right = p;
        } else {
            p.right = x.left;
            if (p.right != null) p.right.parent = p;
            x.left = p;
        }
        p.parent = x; x.parent = g;
        if (g == null) root = x;
        else if (g.left == p) g.left = x;
        else g.right = x;
    }
    // Zig, zig-zig и zig-zag: поднимаем вершину к корню.
    private void splay(Node x) {
        while (x.parent != null) {
            Node p = x.parent, g = p.parent;
            if (g == null) rotate(x);
            else if ((g.left == p) == (p.left == x)) { rotate(p); rotate(x); }
            else { rotate(x); rotate(x); }
        }
    }
    private Node lookup(int key) {
        Node n = root, last = null;
        while (n != null) {
            last = n;
            if (key == n.key) { splay(n); return n; }
            n = key < n.key ? n.left : n.right;
        }
        if (last != null) splay(last);
        return null;
    }
    @Override public String put(Integer key, String value) {
        int k = key;
        Node n = root, p = null;
        while (n != null) {
            p = n;
            if (k == n.key) { String old = n.value; n.value = value; splay(n); return old; }
            n = k < n.key ? n.left : n.right;
        }
        n = new Node(k, value, p);
        if (p == null) root = n;
        else if (k < p.key) p.left = n;
        else p.right = n;
        count++; splay(n); return null;
    }
    @Override public String remove(Object key) {
        Node n = lookup((Integer) key);
        if (n == null) return null;
        String old = n.value;
        Node left = root.left, right = root.right;
        if (left != null) left.parent = null;
        if (right != null) right.parent = null;
        if (left == null) root = right;
        else {
            root = left;
            Node max = left;
            while (max.right != null) max = max.right;
            splay(max);
            root.right = right;
            if (right != null) right.parent = root;
        }
        count--; return old;
    }
    private Node neighbor(int key, boolean lower, boolean inclusive) {
        Node n = root, best = null, last = null;
        while (n != null) {
            last = n;
            if (inclusive && key == n.key) { best = n; break; }
            if (lower ? n.key < key : n.key > key) {
                best = n; n = lower ? n.right : n.left;
            } else n = lower ? n.left : n.right;
        }
        if (last != null) splay(last);
        return best;
    }
    @Override public Integer lowerKey(Integer key) { Node n = neighbor(key, true, false); return n == null ? null : n.key; }
    @Override public Integer floorKey(Integer key) { Node n = neighbor(key, true, true); return n == null ? null : n.key; }
    @Override public Integer ceilingKey(Integer key) { Node n = neighbor(key, false, true); return n == null ? null : n.key; }
    @Override public Integer higherKey(Integer key) { Node n = neighbor(key, false, false); return n == null ? null : n.key; }
    // Снимок пары для дополнительных навигационных методов.
    private static class Pair implements Entry<Integer, String> {
        private final Integer key;
        private final String value;
        Pair(Node n) { key = n.key; value = n.value; }
        public Integer getKey() { return key; }
        public String getValue() { return value; }
        public String setValue(String value) { throw new UnsupportedOperationException(); }
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry)) return false;
            Entry<?, ?> e = (Entry<?, ?>) o;
            return key.equals(e.getKey()) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
        }
        public int hashCode() { return key.hashCode() ^ (value == null ? 0 : value.hashCode()); }
        public String toString() { return key + "=" + value; }
    }
    private Entry<Integer, String> entry(Node n) { return n == null ? null : new Pair(n); }
    @Override public Entry<Integer, String> lowerEntry(Integer key) { return entry(neighbor(key, true, false)); }
    @Override public Entry<Integer, String> floorEntry(Integer key) { return entry(neighbor(key, true, true)); }
    @Override public Entry<Integer, String> ceilingEntry(Integer key) { return entry(neighbor(key, false, true)); }
    @Override public Entry<Integer, String> higherEntry(Integer key) { return entry(neighbor(key, false, false)); }
    @Override public Entry<Integer, String> firstEntry() { return root == null ? null : entry(lookup(firstKey())); }
    @Override public Entry<Integer, String> lastEntry() { return root == null ? null : entry(lookup(lastKey())); }
    @Override public Entry<Integer, String> pollFirstEntry() {
        Entry<Integer, String> e = firstEntry(); if (e != null) remove(e.getKey()); return e;
    }
    @Override public Entry<Integer, String> pollLastEntry() {
        Entry<Integer, String> e = lastEntry(); if (e != null) remove(e.getKey()); return e;
    }
    @Override public NavigableMap<Integer, String> headMap(Integer to, boolean inclusive) { return range(null, false, to, inclusive); }
    @Override public NavigableMap<Integer, String> tailMap(Integer from, boolean inclusive) { return range(from, inclusive, null, false); }
    @Override public NavigableMap<Integer, String> subMap(Integer from, boolean fi, Integer to, boolean ti) { return range(from, fi, to, ti); }
    @Override public NavigableMap<Integer, String> descendingMap() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> navigableKeySet() { throw new UnsupportedOperationException(); }
    @Override public NavigableSet<Integer> descendingKeySet() { throw new UnsupportedOperationException(); }

    @Override public int size() { return count; }
    @Override public boolean isEmpty() { return count == 0; }
    @Override public void clear() { root = null; count = 0; }
    @Override public String get(Object key) {
        Node n = lookup((Integer) key);
        return n == null ? null : n.value;
    }
    @Override public boolean containsKey(Object key) { return lookup((Integer) key) != null; }

    // Итеративный симметричный обход: ключи в порядке возрастания.
    private Node[] ordered() {
        Node[] result = new Node[count];
        Node[] stack = new Node[count];
        int top = 0, pos = 0;
        Node n = root;
        while (n != null || top != 0) {
            while (n != null) { stack[top++] = n; n = n.left; }
            n = stack[--top];
            result[pos++] = n;
            n = n.right;
        }
        return result;
    }
    @Override public boolean containsValue(Object value) {
        for (Node n : ordered())
            if (n.value == null ? value == null : n.value.equals(value)) return true;
        return false;
    }
    @Override public String toString() {
        StringBuilder s = new StringBuilder("{");
        for (Node n : ordered()) {
            if (s.length() > 1) s.append(", ");
            s.append(n.key).append('=').append(n.value);
        }
        return s.append('}').toString();
    }
    @Override public boolean equals(Object other) {
        if (other == this) return true;
        if (!(other instanceof Map)) return false;
        Map<?, ?> m = (Map<?, ?>) other;
        if (m.size() != count) return false;
        try {
            for (Node n : ordered()) {
                Object v = m.get(n.key);
                if (n.value == null ? v != null || !m.containsKey(n.key) : !n.value.equals(v)) return false;
            }
        } catch (ClassCastException | NullPointerException e) { return false; }
        return true;
    }
    @Override public int hashCode() {
        int h = 0;
        for (Node n : ordered()) h += n.key ^ (n.value == null ? 0 : n.value.hashCode());
        return h;
    }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        if (m == this) return;
        for (Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }
    // Представления коллекций не входят в обязательные методы лабораторной.
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

    @Override public Comparator<? super Integer> comparator() { return null; }
    @Override public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.left != null) n = n.left;
        return n.key;
    }
    @Override public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node n = root;
        while (n.right != null) n = n.right;
        return n.key;
    }
    @Override public SortedMap<Integer, String> headMap(Integer toKey) {
        return range(null, false, toKey, false);
    }
    @Override public SortedMap<Integer, String> tailMap(Integer fromKey) {
        return range(fromKey, true, null, false);
    }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        return range(fromKey, true, toKey, false);
    }
    private MySplayMap range(Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        if (from != null && to != null && from > to) throw new IllegalArgumentException();
        MySplayMap m = new MySplayMap();
        for (Node n : ordered()) {
            if (from != null && (n.key < from || (!fromInclusive && n.key == from))) continue;
            if (to != null && (n.key > to || (!toInclusive && n.key == to))) break;
            m.put(n.key, n.value);
        }
        return m;
    }
}
// перемещаю элемент, к которому обратились, в корень дерева.