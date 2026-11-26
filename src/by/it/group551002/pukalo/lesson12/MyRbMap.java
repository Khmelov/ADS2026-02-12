package by.it.group551002.pukalo.lesson12;

import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true, BLACK = false;

    private static class Node {
        Integer key; String value;
        Node left, right, parent;
        boolean color;
        Node(Integer k, String v, boolean c) { key = k; value = v; color = c; }
    }

    private Node root;
    private int size;
    private java.util.Comparator<? super Integer> comparator;

    private boolean isRed(Node n) { return n != null && n.color == RED; }

    private void rotL(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x; x.parent = y;
    }
    private void rotR(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == null) root = x;
        else if (y == y.parent.right) y.parent.right = x;
        else y.parent.left = x;
        x.right = y; y.parent = x;
    }

    private void insertFix(Node z) {
        while (z.parent != null && isRed(z.parent)) {
            Node p = z.parent, g = p.parent;
            if (p == g.left) {
                Node u = g.right;
                if (isRed(u)) { p.color = BLACK; u.color = BLACK; g.color = RED; z = g; }
                else {
                    if (z == p.right) { z = p; rotL(z); p = z.parent; }
                    p.color = BLACK; g.color = RED; rotR(g);
                }
            } else {
                Node u = g.left;
                if (isRed(u)) { p.color = BLACK; u.color = BLACK; g.color = RED; z = g; }
                else {
                    if (z == p.left) { z = p; rotR(z); p = z.parent; }
                    p.color = BLACK; g.color = RED; rotL(g);
                }
            }
        }
        root.color = BLACK;
    }

    private void deleteFix(Node x, Node parent) {
        while (x != root && !isRed(x)) {
            if (x == parent.left) {
                Node w = parent.right;
                if (isRed(w)) { w.color = BLACK; parent.color = RED; rotL(parent); w = parent.right; }
                if (!isRed(w.left) && !isRed(w.right)) {
                    w.color = RED; x = parent; parent = x.parent;
                } else {
                    if (!isRed(w.right)) { w.left.color = BLACK; w.color = RED; rotR(w); w = parent.right; }
                    w.color = parent.color; parent.color = BLACK; w.right.color = BLACK;
                    rotL(parent); x = root; break;
                }
            } else {
                Node w = parent.left;
                if (isRed(w)) { w.color = BLACK; parent.color = RED; rotR(parent); w = parent.left; }
                if (!isRed(w.left) && !isRed(w.right)) {
                    w.color = RED; x = parent; parent = x.parent;
                } else {
                    if (!isRed(w.left)) { w.right.color = BLACK; w.color = RED; rotL(w); w = parent.left; }
                    w.color = parent.color; parent.color = BLACK; w.left.color = BLACK;
                    rotR(parent); x = root; break;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    private Node find(Integer k) {
        Node n = root;
        while (n != null) {
            int c = k.compareTo(n.key);
            if (c == 0) return n;
            n = c < 0 ? n.left : n.right;
        }
        return null;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    private Node minNode(Node n) { while (n.left != null) n = n.left; return n; }
    private Node maxNode(Node n) { while (n.right != null) n = n.right; return n; }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override public String put(Integer key, String value) {
        Node existing = find(key);
        if (existing != null) { String old = existing.value; existing.value = value; return old; }
        Node z = new Node(key, value, RED);
        Node y = null, x = root;
        while (x != null) {
            y = x;
            x = key.compareTo(x.key) < 0 ? x.left : x.right;
        }
        z.parent = y;
        if (y == null) root = z;
        else if (key.compareTo(y.key) < 0) y.left = z;
        else y.right = z;
        size++;
        insertFix(z);
        return null;
    }

    @Override public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Node z = find((Integer) key);
        if (z == null) return null;
        String old = z.value;
        Node y = z, x, xp;
        boolean yColor = y.color;
        if (z.left == null) { x = z.right; xp = z.parent; transplant(z, z.right); }
        else if (z.right == null) { x = z.left; xp = z.parent; transplant(z, z.left); }
        else {
            y = minNode(z.right);
            yColor = y.color;
            x = y.right;
            if (y.parent == z) xp = y;
            else { xp = y.parent; transplant(y, y.right); y.right = z.right; y.right.parent = y; }
            transplant(z, y);
            y.left = z.left; y.left.parent = y; y.color = z.color;
        }
        if (yColor == BLACK) deleteFix(x, xp);
        size--;
        return old;
    }

    @Override public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override public boolean containsKey(Object key) { return key instanceof Integer && find((Integer) key) != null; }

    @Override public boolean containsValue(Object v) { return containsValue(root, v); }
    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null ? n.value == null : v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    @Override public Integer firstKey() { if (root == null) throw new java.util.NoSuchElementException(); return minNode(root).key; }
    @Override public Integer lastKey() { if (root == null) throw new java.util.NoSuchElementException(); return maxNode(root).key; }

    @Override public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap m = new MyRbMap();
        headMap(root, toKey, m);
        return m;
    }
    private void headMap(Node n, Integer to, MyRbMap m) {
        if (n == null) return;
        if (n.key.compareTo(to) < 0) { m.put(n.key, n.value); headMap(n.right, to, m); }
        headMap(n.left, to, m);
    }

    @Override public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap m = new MyRbMap();
        tailMap(root, fromKey, m);
        return m;
    }
    private void tailMap(Node n, Integer from, MyRbMap m) {
        if (n == null) return;
        if (n.key.compareTo(from) >= 0) { m.put(n.key, n.value); tailMap(n.left, from, m); }
        tailMap(n.right, from, m);
    }

    @Override public SortedMap<Integer, String> subMap(Integer f, Integer t) {
        MyRbMap m = new MyRbMap();
        for (Integer k : new Integer[0]) {}
        subMap(root, f, t, m);
        return m;
    }
    private void subMap(Node n, Integer f, Integer t, MyRbMap m) {
        if (n == null) return;
        if (n.key.compareTo(f) >= 0 && n.key.compareTo(t) < 0) m.put(n.key, n.value);
        subMap(n.left, f, t, m); subMap(n.right, f, t, m);
    }

    @Override public java.util.Comparator<? super Integer> comparator() { return null; }

    @Override public void putAll(java.util.Map<? extends Integer, ? extends String> m) {
        for (java.util.Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<java.util.Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("{");
        build(root, sb, new boolean[]{true});
        return sb.append("}").toString();
    }
    private void build(Node n, StringBuilder sb, boolean[] first) {
        if (n == null) return;
        build(n.left, sb, first);
        if (!first[0]) sb.append(", ");
        first[0] = false;
        sb.append(n.key).append("=").append(n.value);
        build(n.right, sb, first);
    }
}