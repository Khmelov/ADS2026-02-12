package by.it.group510901.blyshko.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {
    private static class Node {
        int key;
        String value;
        int height = 1;
        Node left, right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean containsKey(Object key) { return find((Integer) key) != null; }

    @Override
    public String get(Object key) {
        Node node = find((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public boolean containsValue(Object value) { return containsValue(root, value); }

    private boolean containsValue(Node node, Object value) {
        return node != null && ((value == null ? node.value == null : value.equals(node.value))
                || containsValue(node.left, value) || containsValue(node.right, value));
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> map) {
        for (Entry<? extends Integer, ? extends String> entry : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    // These optional views are outside the lesson's required operations.
    @Override
    public Set<Integer> keySet() { throw new UnsupportedOperationException(); }

    @Override
    public Collection<String> values() { throw new UnsupportedOperationException(); }

    @Override
    public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder("{");
        append(root, text);
        return text.append('}').toString();
    }

    private void append(Node node, StringBuilder text) {
        if (node == null) return;
        append(node.left, text);
        if (text.length() > 1) text.append(", ");
        text.append(node.key).append('=').append(node.value);
        append(node.right, text);
    }

    @Override
    public boolean equals(Object object) {
        if (object == this) return true;
        if (!(object instanceof Map<?, ?> map) || map.size() != size) return false;
        return sameEntries(root, map);
    }

    private boolean sameEntries(Node node, Map<?, ?> map) {
        if (node == null) return true;
        Object value = map.get(node.key);
        return (node.value == null ? value == null && map.containsKey(node.key) : node.value.equals(value))
                && sameEntries(node.left, map) && sameEntries(node.right, map);
    }

    @Override
    public int hashCode() { return hash(root); }

    private int hash(Node node) {
        return node == null ? 0 : (Integer.hashCode(node.key) ^ (node.value == null ? 0 : node.value.hashCode()))
                + hash(node.left) + hash(node.right);
    }

    private Node find(Integer key) {
        if (key == null) throw new NullPointerException("key");
        Node node = root;
        while (node != null) {
            int comparison = Integer.compare(key, node.key);
            if (comparison == 0) return node;
            node = comparison < 0 ? node.left : node.right;
        }
        return null;
    }

    private int height(Node node) { return node == null ? 0 : node.height; }

    private void update(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private Node rotateRight(Node node) {
        Node child = node.left;
        node.left = child.right;
        child.right = node;
        update(node);
        update(child);
        return child;
    }

    private Node rotateLeft(Node node) {
        Node child = node.right;
        node.right = child.left;
        child.left = node;
        update(node);
        update(child);
        return child;
    }

    private Node balance(Node node) {
        update(node);
        int difference = height(node.left) - height(node.right);
        if (difference > 1) {
            if (height(node.left.left) < height(node.left.right)) node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (difference < -1) {
            if (height(node.right.right) < height(node.right.left)) node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    @Override
    public String put(Integer key, String value) {
        Node old = find(key);
        if (old != null) {
            String previous = old.value;
            old.value = value;
            return previous;
        }
        root = insert(root, key, value);
        size++;
        return null;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value);
        if (key < node.key) node.left = insert(node.left, key, value);
        else node.right = insert(node.right, key, value);
        return balance(node);
    }

    @Override
    public String remove(Object key) {
        Node old = find((Integer) key);
        if (old == null) return null;
        String previous = old.value;
        root = delete(root, old.key);
        size--;
        return previous;
    }

    private Node delete(Node node, int key) {
        if (key < node.key) node.left = delete(node.left, key);
        else if (key > node.key) node.right = delete(node.right, key);
        else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = node.right;
            while (successor.left != null) successor = successor.left;
            node.key = successor.key;
            node.value = successor.value;
            node.right = delete(node.right, successor.key);
        }
        return balance(node);
    }
}
