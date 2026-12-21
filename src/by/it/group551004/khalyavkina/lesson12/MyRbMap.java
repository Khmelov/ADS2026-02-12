package lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {

    // Левостороннее красно-чёрное дерево (LLRB).
    private static class Node {
        int key;
        String value;
        boolean red = true;
        Node left, right;
        Node(int key, String value) { this.key = key; this.value = value; }
    }
    private Node root;
    private int count;
    private boolean isRed(Node n) { return n != null && n.red; }
    private Node rotateLeft(Node n) {
        Node x = n.right;
        n.right = x.left; x.left = n;
        x.red = n.red; n.red = true; return x;
    }
    private Node rotateRight(Node n) {
        Node x = n.left;
        n.left = x.right; x.right = n;
        x.red = n.red; n.red = true; return x;
    }
    private void flipColors(Node n) {
        n.red = !n.red; n.left.red = !n.left.red; n.right.red = !n.right.red;
    }
    private Node fix(Node n) {
        if (isRed(n.right) && !isRed(n.left)) n = rotateLeft(n);
        if (isRed(n.left) && isRed(n.left.left)) n = rotateRight(n);
        if (isRed(n.left) && isRed(n.right)) flipColors(n);
        return n;
    }
    private Node lookup(int key) {
        Node n = root;
        while (n != null && n.key != key) n = key < n.key ? n.left : n.right;
        return n;
    }
    private Node insert(Node n, int key, String value) {
        if (n == null) return new Node(key, value);
        if (key < n.key) n.left = insert(n.left, key, value);
        else n.right = insert(n.right, key, value);
        return fix(n);
    }
    @Override public String put(Integer key, String value) {
        Node n = lookup(key);
        if (n != null) { String old = n.value; n.value = value; return old; }
        root = insert(root, key, value); root.red = false; count++; return null;
    }
    private Node moveRedLeft(Node n) {
        flipColors(n);
        if (isRed(n.right.left)) {
            n.right = rotateRight(n.right); n = rotateLeft(n); flipColors(n);
        }
        return n;
    }
    private Node moveRedRight(Node n) {
        flipColors(n);
        if (isRed(n.left.left)) { n = rotateRight(n); flipColors(n); }
        return n;
    }
    private Node min(Node n) { while (n.left != null) n = n.left; return n; }
    private Node deleteMin(Node n) {
        if (n.left == null) return null;
        if (!isRed(n.left) && !isRed(n.left.left)) n = moveRedLeft(n);
        n.left = deleteMin(n.left);
        return fix(n);
    }
    private Node delete(Node n, int key) {
        if (key < n.key) {
            if (!isRed(n.left) && !isRed(n.left.left)) n = moveRedLeft(n);
            n.left = delete(n.left, key);
        } else {
            if (isRed(n.left)) n = rotateRight(n);
            if (key == n.key && n.right == null) return null;
            if (!isRed(n.right) && !isRed(n.right.left)) n = moveRedRight(n);
            if (key == n.key) {
                Node x = min(n.right); n.key = x.key; n.value = x.value;
                n.right = deleteMin(n.right);
            } else n.right = delete(n.right, key);
        }
        return fix(n);
    }
    @Override public String remove(Object key) {
        Node n = lookup((Integer) key);
        if (n == null) return null;
        String old = n.value;
        if (!isRed(root.left) && !isRed(root.right)) root.red = true;
        root = delete(root, (Integer) key);
        if (root != null) root.red = false;
        count--; return old;
    }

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
    private MyRbMap range(Integer from, boolean fromInclusive, Integer to, boolean toInclusive) {
        if (from != null && to != null && from > to) throw new IllegalArgumentException();
        MyRbMap m = new MyRbMap();
        for (Node n : ordered()) {
            if (from != null && (n.key < from || (!fromInclusive && n.key == from))) continue;
            if (to != null && (n.key > to || (!toInclusive && n.key == to))) break;
            m.put(n.key, n.value);
        }
        return m;
    }
}
// балансирую дерево поворотами и перекрашиванием узлов.