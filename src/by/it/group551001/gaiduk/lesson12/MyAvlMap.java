package by.it.group551001.gaiduk.lesson12;

import java.util.*;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key; String value; Node left, right; int height;
        Node(Integer key, String value) { this.key = key; this.value = value; this.height = 1; }
    }

    private Node root;
    private int size;

    private int height(Node n) { return n == null ? 0 : n.height; }
    private void updateHeight(Node n) { n.height = 1 + Math.max(height(n.left), height(n.right)); }
    private int balanceFactor(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }

    private Node rotateRight(Node y) {
        Node x = y.left; Node t2 = x.right;
        x.right = y; y.left = t2;
        updateHeight(y); updateHeight(x); return x;
    }
    private Node rotateLeft(Node x) {
        Node y = x.right; Node t2 = y.left;
        y.left = x; x.right = t2;
        updateHeight(x); updateHeight(y); return y;
    }
    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);
        if (bf > 1) { if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left); return rotateRight(n); }
        if (bf < -1) { if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right); return rotateLeft(n); }
        return n;
    }

    @Override public String put(Integer key, String value) {
        String[] old = new String[1];
        root = put(root, key, value, old);
        return old[0];
    }
    private Node put(Node n, Integer key, String value, String[] old) {
        if (n == null) { size++; return new Node(key, value); }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) n.left = put(n.left, key, value, old);
        else if (cmp > 0) n.right = put(n.right, key, value, old);
        else { old[0] = n.value; n.value = value; return n; }
        return balance(n);
    }

    @Override public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return cur.value;
        }
        return null;
    }

    @Override public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp < 0) cur = cur.left;
            else if (cmp > 0) cur = cur.right;
            else return true;
        }
        return false;
    }

    @Override public boolean containsValue(Object value) { return containsValue(root, value); }
    private boolean containsValue(Node n, Object value) {
        if (n == null) return false;
        if (value == null) { if (n.value == null) return true; }
        else if (value.equals(n.value)) return true;
        return containsValue(n.left, value) || containsValue(n.right, value);
    }

    @Override public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        String[] old = new String[1];
        root = remove(root, (Integer) key, old);
        return old[0];
    }
    private Node remove(Node n, Integer key, String[] old) {
        if (n == null) return null;
        int cmp = key.compareTo(n.key);
        if (cmp < 0) n.left = remove(n.left, key, old);
        else if (cmp > 0) n.right = remove(n.right, key, old);
        else {
            old[0] = n.value; size--;
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node min = n.right; while (min.left != null) min = min.left;
            n.key = min.key; n.value = min.value;
            n.right = removeMin(n.right);
        }
        return balance(n);
    }
    private Node removeMin(Node n) {
        if (n.left == null) return n.right;
        n.left = removeMin(n.left);
        return balance(n);
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> set = new LinkedHashSet<>();
        inOrderKeys(root, set); return set;
    }
    private void inOrderKeys(Node n, Set<Integer> set) {
        if (n == null) return;
        inOrderKeys(n.left, set); set.add(n.key); inOrderKeys(n.right, set);
    }

    @Override
    public Collection<String> values() {
        List<String> list = new ArrayList<>();
        inOrderValues(root, list); return list;
    }
    private void inOrderValues(Node n, List<String> list) {
        if (n == null) return;
        inOrderValues(n.left, list); list.add(n.value); inOrderValues(n.right, list);
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        Set<Map.Entry<Integer, String>> set = new LinkedHashSet<>();
        inOrderEntries(root, set); return set;
    }
    private void inOrderEntries(Node n, Set<Map.Entry<Integer, String>> set) {
        if (n == null) return;
        inOrderEntries(n.left, set);
        set.add(new AbstractMap.SimpleEntry<>(n.key, n.value));
        inOrderEntries(n.right, set);
    }

    @Override
    public boolean equals(Object o) {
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
    @Override
    public int hashCode() {
        int h = 0;
        for (Map.Entry<Integer, String> e : entrySet()) h += e.hashCode();
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }
    private void inOrder(Node n, StringBuilder sb) {
        if (n == null) return;
        inOrder(n.left, sb);
        sb.append(n.key).append('=').append(n.value).append(", ");
        inOrder(n.right, sb);
    }
}