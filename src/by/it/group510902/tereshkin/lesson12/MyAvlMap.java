package by.it.group510902.tereshkin.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left, right;
        int height;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;
    private boolean sizeIncreased;   // флаг для put
    private String previousValue;    // предыдущее значение для put

    // ==================== Map: обязательные методы ====================

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public String put(Integer key, String value) {
        previousValue = null;
        sizeIncreased = false;
        root = insert(root, key, value);
        if (sizeIncreased) size++;
        return previousValue;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        String prev = get(k);
        boolean[] removed = new boolean[1];
        root = removeNode(root, k, removed);
        if (removed[0]) size--;
        return prev;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Node n = find(root, (Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        return find(root, (Integer) key) != null;
    }

    // ==================== toString в формате TreeMap ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        buildString(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private void buildString(Node n, StringBuilder sb) {
        if (n == null) return;
        buildString(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append("=").append(n.value);
        buildString(n.right, sb);
    }

    // ==================== AVL: вставка ====================

    private Node insert(Node n, Integer key, String value) {
        if (n == null) {
            sizeIncreased = true;
            return new Node(key, value);
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = insert(n.left, key, value);
        } else if (cmp > 0) {
            n.right = insert(n.right, key, value);
        } else {
            previousValue = n.value;
            n.value = value;
            sizeIncreased = false;
            return n;
        }
        return balance(n);
    }

    // ==================== AVL: удаление ====================

    private Node removeNode(Node n, Integer key, boolean[] removed) {
        if (n == null) return null;
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = removeNode(n.left, key, removed);
        } else if (cmp > 0) {
            n.right = removeNode(n.right, key, removed);
        } else {
            removed[0] = true;
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node min = n.right;
            while (min.left != null) min = min.left;
            n.key = min.key;
            n.value = min.value;
            n.right = removeMin(n.right);
        }
        return balance(n);
    }

    private Node removeMin(Node n) {
        if (n.left == null) return n.right;
        n.left = removeMin(n.left);
        return balance(n);
    }

    // ==================== AVL: поиск ====================

    private Node find(Node n, Integer key) {
        while (n != null) {
            int cmp = key.compareTo(n.key);
            if (cmp < 0) n = n.left;
            else if (cmp > 0) n = n.right;
            else return n;
        }
        return null;
    }

    // ==================== AVL: балансировка ====================

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(Node n) {
        return height(n.right) - height(n.left);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);
        if (bf > 1) {
            if (balanceFactor(n.right) < 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        if (bf < -1) {
            if (balanceFactor(n.left) > 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        return n;
    }

    // ==================== Остальные методы Map ====================

    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}