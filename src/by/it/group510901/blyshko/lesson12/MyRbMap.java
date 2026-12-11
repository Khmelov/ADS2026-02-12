package by.it.group510901.blyshko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {
    private static class Node {
        int key;
        String value;
        boolean red = true;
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

    @Override
    public Comparator<? super Integer> comparator() { return null; }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node node = root;
        while (node.left != null) node = node.left;
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node node = root;
        while (node.right != null) node = node.right;
        return node.key;
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null) throw new NullPointerException("toKey");
        return range(null, false, toKey, false);
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null) throw new NullPointerException("fromKey");
        return range(fromKey, true, null, false);
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        if (fromKey > toKey) throw new IllegalArgumentException("fromKey > toKey");
        return range(fromKey, true, toKey, false);
    }

    private MyRbMap range(Integer from, boolean includeFrom, Integer to, boolean includeTo) {
        MyRbMap result = new MyRbMap();
        copyRange(root, result, from, includeFrom, to, includeTo);
        return result;
    }

    private void copyRange(Node node, MyRbMap result, Integer from, boolean includeFrom,
                           Integer to, boolean includeTo) {
        if (node == null) return;
        boolean above = from == null || node.key > from || includeFrom && node.key == from;
        boolean below = to == null || node.key < to || includeTo && node.key == to;
        if (above) copyRange(node.left, result, from, includeFrom, to, includeTo);
        if (above && below) result.put(node.key, node.value);
        if (below) copyRange(node.right, result, from, includeFrom, to, includeTo);
    }

    private boolean red(Node node) { return node != null && node.red; }

    private Node rotateLeft(Node node) {
        Node child = node.right;
        node.right = child.left;
        child.left = node;
        child.red = node.red;
        node.red = true;
        return child;
    }

    private Node rotateRight(Node node) {
        Node child = node.left;
        node.left = child.right;
        child.right = node;
        child.red = node.red;
        node.red = true;
        return child;
    }

    private void flipColors(Node node) {
        node.red = !node.red;
        node.left.red = !node.left.red;
        node.right.red = !node.right.red;
    }

    private Node balance(Node node) {
        if (red(node.right) && !red(node.left)) node = rotateLeft(node);
        if (red(node.left) && red(node.left.left)) node = rotateRight(node);
        if (red(node.left) && red(node.right)) flipColors(node);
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
        root.red = false;
        size++;
        return null;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value);
        if (key < node.key) node.left = insert(node.left, key, value);
        else node.right = insert(node.right, key, value);
        return balance(node);
    }

    // Move a red link towards the branch from which a node will be deleted.
    private Node moveRedLeft(Node node) {
        flipColors(node);
        if (red(node.right.left)) {
            node.right = rotateRight(node.right);
            node = rotateLeft(node);
            flipColors(node);
        }
        return node;
    }

    private Node moveRedRight(Node node) {
        flipColors(node);
        if (red(node.left.left)) {
            node = rotateRight(node);
            flipColors(node);
        }
        return node;
    }

    @Override
    public String remove(Object key) {
        Node old = find((Integer) key);
        if (old == null) return null;
        String previous = old.value;
        int removedKey = old.key;
        if (!red(root.left) && !red(root.right)) root.red = true;
        root = delete(root, removedKey);
        if (root != null) root.red = false;
        size--;
        return previous;
    }

    private Node deleteMin(Node node) {
        if (node.left == null) return null;
        if (!red(node.left) && !red(node.left.left)) node = moveRedLeft(node);
        node.left = deleteMin(node.left);
        return balance(node);
    }

    private Node delete(Node node, int key) {
        if (key < node.key) {
            if (!red(node.left) && !red(node.left.left)) node = moveRedLeft(node);
            node.left = delete(node.left, key);
        } else {
            if (red(node.left)) node = rotateRight(node);
            if (key == node.key && node.right == null) return null;
            if (!red(node.right) && !red(node.right.left)) node = moveRedRight(node);
            if (key == node.key) {
                Node successor = node.right;
                while (successor.left != null) successor = successor.left;
                node.key = successor.key;
                node.value = successor.value;
                node.right = deleteMin(node.right);
            } else node.right = delete(node.right, key);
        }
        return balance(node);
    }
}
