package by.it.group510902.omelkovich.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right;
        int height = 1;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size = 0;
    private String oldValue;
    private String removed;

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void update(Node n) {
        n.height = Math.max(height(n.left), height(n.right)) + 1;
    }

    private int balance(Node n) {
        return height(n.left) - height(n.right);
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        update(y);
        update(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        update(x);
        update(y);
        return y;
    }

    private Node rebalance(Node n) {
        update(n);
        int b = balance(n);
        if (b > 1) {                         // левое поддерево выше
            if (balance(n.left) < 0) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        if (b < -1) {                        // правое поддерево выше
            if (balance(n.right) > 0) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    private Node insert(Node n, int key, String value) {
        if (n == null) {
            size++;
            return new Node(key, value); // новый лист
        }
        if (key < n.key) {
            n.left = insert(n.left, key, value);
        } else if (key > n.key) {
            n.right = insert(n.right, key, value);
        } else {
            oldValue = n.value;
            n.value = value;
            return n;
        }
        return rebalance(n);
    }

    private Node min(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    private Node removeMin(Node n) {
        if (n.left == null) return n.right;
        n.left = removeMin(n.left);
        return rebalance(n);
    }

    private Node delete(Node n, int key) {
        if (n == null) return null;
        if (key < n.key) {
            n.left = delete(n.left, key);
        } else if (key > n.key) {
            n.right = delete(n.right, key);
        } else {
            removed = n.value;
            size--;
            if (n.left == null) return n.right;
            if (n.right == null) return n.left;
            Node m = min(n.right);           // замена: минимум правого поддерева
            m.right = removeMin(n.right);
            m.left = n.left;
            n = m;
        }
        return rebalance(n);
    }

    private Node findNode(Object key) {
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        Node n = root;
        while (n != null) {
            if (k < n.key) n = n.left;
            else if (k > n.key) n = n.right;
            else return n;
        }
        return null;
    }

    private void print(Node n, StringBuilder sb) {
        if (n == null) return;
        print(n.left, sb);
        if (sb.length() > 1) sb.append(", ");
        sb.append(n.key).append('=').append(n.value);
        print(n.right, sb);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        print(root, sb);
        return sb.append("}").toString();
    }

    @Override
    public String put(Integer key, String value) {
        oldValue = null;
        root = insert(root, key, value);
        return oldValue;
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        removed = null;
        root = delete(root, (Integer) key);
        return removed;
    }

    @Override
    public String get(Object key) {
        Node n = findNode(key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) {
        return findNode(key) != null;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /////////////////////////////////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////////////////////////////////

    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
