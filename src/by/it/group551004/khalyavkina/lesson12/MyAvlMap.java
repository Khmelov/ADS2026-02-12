package lesson12;

import java.util.*;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key, height = 1;
        String value;
        Node left, right;
        Node(int key, String value) { this.key = key; this.value = value; }
    }
    private Node root;
    private int count;

    private int height(Node n) { return n == null ? 0 : n.height; }
    private void update(Node n) { n.height = 1 + Math.max(height(n.left), height(n.right)); }
    private int balanceFactor(Node n) { return height(n.left) - height(n.right); }
    private Node rotateRight(Node n) {
        Node x = n.left;
        n.left = x.right; x.right = n;
        update(n); update(x); return x;
    }
    private Node rotateLeft(Node n) {
        Node x = n.right;
        n.right = x.left; x.left = n;
        update(n); update(x); return x;
    }
    private Node balance(Node n) {
        update(n);
        if (balanceFactor(n) > 1) {
            if (balanceFactor(n.left) < 0) n.left = rotateLeft(n.left);
            return rotateRight(n);
        }
        if (balanceFactor(n) < -1) {
            if (balanceFactor(n.right) > 0) n.right = rotateRight(n.right);
            return rotateLeft(n);
        }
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
        return balance(n);
    }
    @Override public String put(Integer key, String value) {
        Node n = lookup(key);
        if (n != null) { String old = n.value; n.value = value; return old; }
        root = insert(root, key, value); count++; return null;
    }
    private Node delete(Node n, int key) {
        if (key < n.key) n.left = delete(n.left, key);
        else if (key > n.key) n.right = delete(n.right, key);
        else {
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node successor = n.right;
            while (successor.left != null) successor = successor.left;
            n.key = successor.key; n.value = successor.value;
            n.right = delete(n.right, successor.key);
        }
        return balance(n);
    }
    @Override public String remove(Object key) {
        Node n = lookup((Integer) key);
        if (n == null) return null;
        String old = n.value;
        root = delete(root, (Integer) key); count--; return old;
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
}
// балансирую дерево по высоте поддеревьев.