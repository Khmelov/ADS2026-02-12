package by.it.group551001.gaiduk.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {

    private static final boolean RED = true, BLACK = false;

    private static class Node {
        Integer key;
        String value;
        Node left, right, parent;
        boolean color;
        Node(Integer k, String v, boolean c) { key = k; value = v; color = c; }
    }

    private Node root;
    private int size;

    // ---------- RB helpers ----------
    private boolean isRed(Node x) { return x != null && x.color == RED; }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.left) x.parent.left = y;
        else x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != null) y.right.parent = x;
        y.parent = x.parent;
        if (x.parent == null) root = y;
        else if (x == x.parent.right) x.parent.right = y;
        else x.parent.left = y;
        y.right = x;
        x.parent = y;
    }

    private void fixAfterInsertion(Node z) {
        z.color = RED;
        while (z != root && isRed(z.parent)) {
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right;
                if (isRed(y)) {
                    z.parent.color = BLACK; y.color = BLACK;
                    z.parent.parent.color = RED; z = z.parent.parent;
                } else {
                    if (z == z.parent.right) { z = z.parent; rotateLeft(z); }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node y = z.parent.parent.left;
                if (isRed(y)) {
                    z.parent.color = BLACK; y.color = BLACK;
                    z.parent.parent.color = RED; z = z.parent.parent;
                } else {
                    if (z == z.parent.left) { z = z.parent; rotateRight(z); }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    private void fixAfterDeletion(Node x, Node parent) {
        while (x != root && !isRed(x)) {
            if (x == parent.left) {
                Node sib = parent.right;
                if (isRed(sib)) {
                    sib.color = BLACK; parent.color = RED;
                    rotateLeft(parent); sib = parent.right;
                }
                if (!isRed(sib.left) && !isRed(sib.right)) {
                    sib.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(sib.right)) {
                        if (sib.left != null) sib.left.color = BLACK;
                        sib.color = RED; rotateRight(sib); sib = parent.right;
                    }
                    sib.color = parent.color;
                    parent.color = BLACK;
                    if (sib.right != null) sib.right.color = BLACK;
                    rotateLeft(parent); x = root;
                }
            } else {
                Node sib = parent.left;
                if (isRed(sib)) {
                    sib.color = BLACK; parent.color = RED;
                    rotateRight(parent); sib = parent.left;
                }
                if (!isRed(sib.left) && !isRed(sib.right)) {
                    sib.color = RED;
                    x = parent;
                    parent = x.parent;
                } else {
                    if (!isRed(sib.left)) {
                        if (sib.right != null) sib.right.color = BLACK;
                        sib.color = RED; rotateLeft(sib); sib = parent.left;
                    }
                    sib.color = parent.color;
                    parent.color = BLACK;
                    if (sib.left != null) sib.left.color = BLACK;
                    rotateRight(parent); x = root;
                }
            }
        }
        if (x != null) x.color = BLACK;
    }

    private Node findNode(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur;
        }
        return null;
    }

    private Node minimum(Node n) { while (n.left != null) n = n.left; return n; }
    private Node maximum(Node n) { while (n.right != null) n = n.right; return n; }

    // ---------- Map ----------
    @Override public String put(Integer key, String value) {
        Node parent = null, cur = root; int cmp = 0;
        while (cur != null) {
            parent = cur; cmp = key.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else { String old = cur.value; cur.value = value; return old; }
        }
        Node n = new Node(key, value, RED);
        n.parent = parent;
        if (parent == null) root = n;
        else if (cmp < 0) parent.left = n;
        else parent.right = n;
        size++; fixAfterInsertion(n); return null;
    }

    @Override public String get(Object key) { Node n = findNode(key); return n == null ? null : n.value; }
    @Override public boolean containsKey(Object key) { return findNode(key) != null; }
    @Override public boolean containsValue(Object value) { return containsValue(root, value); }
    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null) { if (n.value == null) return true; }
        else if (v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    @Override public String remove(Object key) {
        Node z = findNode(key);
        if (z == null) return null;
        String old = z.value;
        Node y = z, x, xParent;
        boolean yC = y.color;
        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = minimum(z.right); yC = y.color; x = y.right;
            if (y.parent == z) {
                xParent = y;
            } else {
                xParent = y.parent;
                transplant(y, y.right);
                y.right = z.right; y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left; y.left.parent = y; y.color = z.color;
        }
        if (yC == BLACK) fixAfterDeletion(x, xParent);
        size--;
        return old;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;
        if (v != null) v.parent = u.parent;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet())
            put(e.getKey(), e.getValue());
    }

    @Override public Set<Integer> keySet() {
        Set<Integer> s = new LinkedHashSet<>(); inOrderKeys(root, s); return s;
    }
    private void inOrderKeys(Node n, Set<Integer> s) {
        if (n == null) return;
        inOrderKeys(n.left, s); s.add(n.key); inOrderKeys(n.right, s);
    }
    @Override public Collection<String> values() {
        List<String> l = new ArrayList<>(); inOrderValues(root, l); return l;
    }
    private void inOrderValues(Node n, List<String> l) {
        if (n == null) return;
        inOrderValues(n.left, l); l.add(n.value); inOrderValues(n.right, l);
    }
    @Override public Set<Map.Entry<Integer, String>> entrySet() {
        Set<Map.Entry<Integer, String>> s = new LinkedHashSet<>(); inOrderEntries(root, s); return s;
    }
    private void inOrderEntries(Node n, Set<Map.Entry<Integer, String>> s) {
        if (n == null) return;
        inOrderEntries(n.left, s);
        s.add(new AbstractMap.SimpleEntry<>(n.key, n.value));
        inOrderEntries(n.right, s);
    }

    // ================== SortedMap ==================
    @Override public Comparator<? super Integer> comparator() { return null; }

    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        MyRbMap m = new MyRbMap();
        addRange(root, fromKey, toKey, m);
        return m;
    }
    private void addRange(Node n, Integer from, Integer to, MyRbMap m) {
        if (n == null) return;
        if (n.key.compareTo(from) < 0) addRange(n.right, from, to, m);
        else if (n.key.compareTo(to) >= 0) addRange(n.left, from, to, m);
        else {
            m.put(n.key, n.value);
            addRange(n.left, from, to, m);
            addRange(n.right, from, to, m);
        }
    }

    @Override public MyRbMap headMap(Integer toKey) {
        MyRbMap m = new MyRbMap();
        addHead(root, toKey, m);
        return m;
    }
    private void addHead(Node n, Integer toKey, MyRbMap m) {
        if (n == null) return;
        if (n.key.compareTo(toKey) < 0) {
            m.put(n.key, n.value);
            addHead(n.left, toKey, m); addHead(n.right, toKey, m);
        } else addHead(n.left, toKey, m);
    }

    @Override public MyRbMap tailMap(Integer fromKey) {
        MyRbMap m = new MyRbMap();
        addTail(root, fromKey, m);
        return m;
    }
    private void addTail(Node n, Integer fromKey, MyRbMap m) {
        if (n == null) return;
        if (n.key.compareTo(fromKey) >= 0) {
            m.put(n.key, n.value);
            addTail(n.left, fromKey, m); addTail(n.right, fromKey, m);
        } else addTail(n.right, fromKey, m);
    }

    @Override public Integer firstKey() { return root == null ? null : minimum(root).key; }
    @Override public Integer lastKey()  { return root == null ? null : maximum(root).key; }

    // ---------- equals / hashCode / toString ----------
    @Override public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof Map)) return false;
        Map<?, ?> m = (Map<?, ?>) o;
        if (m.size() != size()) return false;
        for (Map.Entry<Integer, String> e : entrySet()) {
            Integer k = e.getKey(); String v = e.getValue();
            if (v == null) { if (!(m.get(k) == null && m.containsKey(k))) return false; }
            else if (!v.equals(m.get(k))) return false;
        }
        return true;
    }
    @Override public int hashCode() {
        int h = 0; for (Map.Entry<Integer, String> e : entrySet()) h += e.hashCode(); return h;
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}"); return sb.toString();
    }
    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        inOrder(n.right, sb);
    }
}