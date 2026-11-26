package by.it.group551002.pukalo.lesson12;

import java.util.Map;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right;
        int height;
        Node(Integer k, String v) { key = k; value = v; height = 1; }
    }

    private Node root;
    private int size;

    private int h(Node n) { return n == null ? 0 : n.height; }
    private void upd(Node n) { n.height = 1 + Math.max(h(n.left), h(n.right)); }
    private int bal(Node n) { return n == null ? 0 : h(n.left) - h(n.right); }

    private Node rotR(Node y) {
        Node x = y.left; Node t = x.right;
        x.right = y; y.left = t;
        upd(y); upd(x); return x;
    }
    private Node rotL(Node x) {
        Node y = x.right; Node t = y.left;
        y.left = x; x.right = t;
        upd(x); upd(y); return y;
    }
    private Node rebalance(Node n) {
        upd(n);
        int b = bal(n);
        if (b > 1) {
            if (bal(n.left) < 0) n.left = rotL(n.left);
            return rotR(n);
        }
        if (b < -1) {
            if (bal(n.right) > 0) n.right = rotR(n.right);
            return rotL(n);
        }
        return n;
    }

    private Node insert(Node n, Integer k, String v) {
        if (n == null) { size++; return new Node(k, v); }
        int c = k.compareTo(n.key);
        if (c < 0) n.left = insert(n.left, k, v);
        else if (c > 0) n.right = insert(n.right, k, v);
        else { n.value = v; return n; }
        return rebalance(n);
    }

    private Node minNode(Node n) { while (n.left != null) n = n.left; return n; }

    private Node delete(Node n, Integer k) {
        if (n == null) return null;
        int c = k.compareTo(n.key);
        if (c < 0) n.left = delete(n.left, k);
        else if (c > 0) n.right = delete(n.right, k);
        else {
            if (n.left == null || n.right == null) {
                n = (n.left != null) ? n.left : n.right;
                size--;
                if (n == null) return null;
            } else {
                Node m = minNode(n.right);
                n.key = m.key; n.value = m.value;
                n.right = delete(n.right, m.key);
            }
        }
        return rebalance(n);
    }

    private Node find(Node n, Object k) {
        if (!(k instanceof Integer)) return null;
        Integer key = (Integer) k;
        while (n != null) {
            int c = key.compareTo(n.key);
            if (c == 0) return n;
            n = c < 0 ? n.left : n.right;
        }
        return null;
    }

    private void build(Node n, StringBuilder sb, boolean[] first) {
        if (n == null) return;
        build(n.left, sb, first);
        if (!first[0]) sb.append(", ");
        first[0] = false;
        sb.append(n.key).append("=").append(n.value);
        build(n.right, sb, first);
    }

    private boolean containsValue(Node n, Object v) {
        if (n == null) return false;
        if (v == null ? n.value == null : v.equals(n.value)) return true;
        return containsValue(n.left, v) || containsValue(n.right, v);
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override public String put(Integer key, String value) {
        Node n = find(root, key);
        String old = n == null ? null : n.value;
        root = insert(root, key, value);
        return old;
    }

    @Override public String remove(Object key) {
        Node n = find(root, key);
        if (n == null) return null;
        String old = n.value;
        root = delete(root, (Integer) key);
        return old;
    }

    @Override public String get(Object key) {
        Node n = find(root, key);
        return n == null ? null : n.value;
    }

    @Override public boolean containsKey(Object key) { return find(root, key) != null; }
    @Override public boolean containsValue(Object v) { return containsValue(root, v); }

    @Override public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet())
            put(e.getKey(), e.getValue());
    }

    @Override public java.util.Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public java.util.Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public java.util.Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("{");
        build(root, sb, new boolean[]{true});
        return sb.append("}").toString();
    }
}