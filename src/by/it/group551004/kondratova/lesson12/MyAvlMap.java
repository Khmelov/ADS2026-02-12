package by.it.group551004.kondratova.lesson12;

import java.util.Map;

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

    // ==================== AVL helpers ====================

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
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
            if (balanceFactor(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        if (bf < -1) {
            if (balanceFactor(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    // ==================== Map basics ====================

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof Integer)) return false;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp == 0) return true;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return false;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueHelper(root, value);
    }

    private boolean containsValueHelper(Node n, Object value) {
        if (n == null) return false;
        if (value == null ? n.value == null : value.equals(n.value)) return true;
        return containsValueHelper(n.left, value) || containsValueHelper(n.right, value);
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        Integer k = (Integer) key;
        Node cur = root;
        while (cur != null) {
            int cmp = k.compareTo(cur.key);
            if (cmp == 0) return cur.value;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        String[] old = new String[1];
        boolean[] inserted = new boolean[1];
        root = insert(root, key, value, old, inserted);
        if (inserted[0]) size++;
        return old[0];
    }

    private Node insert(Node n, Integer key, String value, String[] old, boolean[] inserted) {
        if (n == null) {
            inserted[0] = true;
            return new Node(key, value);
        }
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = insert(n.left, key, value, old, inserted);
        } else if (cmp > 0) {
            n.right = insert(n.right, key, value, old, inserted);
        } else {
            old[0] = n.value;
            n.value = value;
            return n;
        }
        return balance(n);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        String[] removed = new String[1];
        root = delete(root, (Integer) key, removed);
        return removed[0];
    }

    private Node delete(Node n, Integer key, String[] removed) {
        if (n == null) return null;
        int cmp = key.compareTo(n.key);
        if (cmp < 0) {
            n.left = delete(n.left, key, removed);
        } else if (cmp > 0) {
            n.right = delete(n.right, key, removed);
        } else {
            removed[0] = n.value;
            size--;
            if (n.left == null && n.right == null) return null;
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            // Узел с двумя детьми: берём минимум из правого поддерева
            Node min = n.right;
            while (min.left != null) min = min.left;
            n.key = min.key;
            n.value = min.value;
            String[] dummy = new String[1];
            n.right = deleteMin(n.right, dummy);
            // size уже уменьшен внутри deleteMin — компенсируем
            size++;
        }
        return balance(n);
    }

    private Node deleteMin(Node n, String[] removed) {
        if (n.left == null) {
            removed[0] = n.value;
            size--;
            return n.right;
        }
        n.left = deleteMin(n.left, removed);
        return balance(n);
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Map.Entry<? extends Integer, ? extends String> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public java.util.Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public java.util.Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inorder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        sb.append(n.key).append("=").append(n.value).append(", ");
        inorder(n.right, sb);
    }
}