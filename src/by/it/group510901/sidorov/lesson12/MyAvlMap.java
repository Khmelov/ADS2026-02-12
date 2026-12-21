package by.it.group510901.sidorov.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        int height = 1;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    // Вспомогательные методы дерева

    private Node find(int key) {
        Node n = root;
        while (n != null) {
            if (key < n.key) {
                n = n.left;
            } else if (key > n.key) {
                n = n.right;
            } else {
                return n;
            }
        }
        return null;
    }

    private Node rotateRight(Node n) {
        Node l = n.left;
        n.left = l.right;
        l.right = n;
        int hl = n.left == null ? 0 : n.left.height;
        int hr = n.right == null ? 0 : n.right.height;
        n.height = (hl > hr ? hl : hr) + 1;
        hl = l.left == null ? 0 : l.left.height;
        l.height = (hl > n.height ? hl : n.height) + 1;
        return l;
    }

    private Node rotateLeft(Node n) {
        Node r = n.right;
        n.right = r.left;
        r.left = n;
        int hl = n.left == null ? 0 : n.left.height;
        int hr = n.right == null ? 0 : n.right.height;
        n.height = (hl > hr ? hl : hr) + 1;
        hr = r.right == null ? 0 : r.right.height;
        r.height = (n.height > hr ? n.height : hr) + 1;
        return r;
    }

    private Node balance(Node n) {
        int hl = n.left == null ? 0 : n.left.height;
        int hr = n.right == null ? 0 : n.right.height;
        n.height = (hl > hr ? hl : hr) + 1;

        if (hl - hr > 1) { // Перевес влево
            int hll = n.left.left == null ? 0 : n.left.left.height;
            int hlr = n.left.right == null ? 0 : n.left.right.height;
            if (hlr > hll) {
                n.left = rotateLeft(n.left);
            }
            return rotateRight(n);
        }
        if (hr - hl > 1) { // Перевес вправо
            int hrl = n.right.left == null ? 0 : n.right.left.height;
            int hrr = n.right.right == null ? 0 : n.right.right.height;
            if (hrl > hrr) {
                n.right = rotateRight(n.right);
            }
            return rotateLeft(n);
        }
        return n;
    }

    private Node insert(Node n, int key, String value) {
        if (n == null) {
            return new Node(key, value);
        }
        if (key < n.key) {
            n.left = insert(n.left, key, value);
        } else {
            n.right = insert(n.right, key, value);
        }
        return balance(n);
    }

    private Node delete(Node n, int key) {
        if (n == null) {
            return null;
        }
        if (key < n.key) {
            n.left = delete(n.left, key);
        } else if (key > n.key) {
            n.right = delete(n.right, key);
        } else {
            if (n.left == null) {
                return n.right;
            }
            if (n.right == null) {
                return n.left;
            }
            Node min = n.right;
            while (min.left != null) {
                min = min.left;
            }
            n.key = min.key;
            n.value = min.value;
            n.right = delete(n.right, min.key);
        }
        return balance(n);
    }

    private void collect(Node n, StringBuilder sb) {
        if (n == null) {
            return;
        }
        collect(n.left, sb);
        sb.append(", ").append(n.key).append("=").append(n.value);
        collect(n.right, sb);
    }

    // Обязательные методы

    @Override
    public String toString() {
        if (size == 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        collect(root, sb);
        return "{" + sb.substring(2) + "}";
    }

    @Override
    public String put(Integer key, String value) {
        Node n = find(key);
        if (n != null) {
            String old = n.value;
            n.value = value;
            return old;
        }
        root = insert(root, key, value);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        Node n = find((Integer) key);
        if (n == null) {
            return null;
        }
        String old = n.value;
        root = delete(root, (Integer) key);
        size--;
        return old;
    }

    @Override
    public String get(Object key) {
        Node n = find((Integer) key);
        return n == null ? null : n.value;
    }

    @Override
    public boolean containsKey(Object key) { return find((Integer) key) != null; }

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

    @Override public boolean containsValue(Object value) { return false; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { }
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { return null; }
}