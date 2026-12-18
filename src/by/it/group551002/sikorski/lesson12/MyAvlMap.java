package by.it.group551002.sikorski.lesson12;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Карта на основе АВЛ-дерева.
 * Балансировка выполняется после каждой вставки и удаления,
 * поэтому высота дерева остаётся O(log n).
 */
public class    MyAvlMap implements Map<Integer, String> {

    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        int height = 1;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    private static int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private static void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private static int balance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private static Node rotateRight(Node node) {
        Node left = node.left;
        node.left = left.right;
        left.right = node;
        updateHeight(node);
        updateHeight(left);
        return left;
    }

    private static Node rotateLeft(Node node) {
        Node right = node.right;
        node.right = right.left;
        right.left = node;
        updateHeight(node);
        updateHeight(right);
        return right;
    }

    private static Node rebalance(Node node) {
        updateHeight(node);
        int b = balance(node);
        if (b > 1) {
            if (balance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (b < -1) {
            if (balance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private static Node minNode(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private static Node removeMin(Node node) {
        if (node.left == null) {
            return node.right;
        }
        node.left = removeMin(node.left);
        return rebalance(node);
    }

    private static Node removeNode(Node node, Integer key) {
        if (node == null) {
            return null;
        }
        int cmp = Integer.compare(key, node.key);
        if (cmp < 0) {
            node.left = removeNode(node.left, key);
        } else if (cmp > 0) {
            node.right = removeNode(node.right, key);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node successor = minNode(node.right);
            successor.right = removeMin(node.right);
            successor.left = node.left;
            return rebalance(successor);
        }
        return rebalance(node);
    }

    private Node findNode(Integer key) {
        Node node = root;
        while (node != null) {
            int cmp = Integer.compare(key, node.key);
            if (cmp == 0) {
                return node;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder out = new StringBuilder("{");
        appendInOrder(root, out);
        return out.append('}').toString();
    }

    private void appendInOrder(Node node, StringBuilder out) {
        if (node == null) {
            return;
        }
        appendInOrder(node.left, out);
        if (out.length() > 1) {
            out.append(", ");
        }
        out.append(node.key).append('=').append(node.value);
        appendInOrder(node.right, out);
    }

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
    public boolean containsKey(Object key) {
        return key instanceof Integer && findNode((Integer) key) != null;
    }

    @Override
    public boolean containsValue(Object value) {
        for (Node node : nodes()) {
            if (Objects.equals(node.value, value)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Node node = findNode((Integer) key);
        return node == null ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        Objects.requireNonNull(key);
        String old = get(key);
        root = insert(root, key, value);
        return old;
    }

    private Node insert(Node node, Integer key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        int cmp = Integer.compare(key, node.key);
        if (cmp == 0) {
            node.value = value;
        } else if (cmp < 0) {
            node.left = insert(node.left, key, value);
        } else {
            node.right = insert(node.right, key, value);
        }
        return rebalance(node);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        Integer integerKey = (Integer) key;
        String old = get(integerKey);
        if (old == null && !containsKey(integerKey)) {
            return null;
        }
        root = removeNode(root, integerKey);
        size--;
        return old;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        for (Entry<? extends Integer, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public Set<Integer> keySet() {
        Set<Integer> keys = new LinkedHashSet<>();
        for (Node node : nodes()) {
            keys.add(node.key);
        }
        return keys;
    }

    @Override
    public Collection<String> values() {
        Collection<String> values = new ArrayList<>();
        for (Node node : nodes()) {
            values.add(node.value);
        }
        return values;
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        Set<Entry<Integer, String>> entries = new LinkedHashSet<>();
        for (Node node : nodes()) {
            entries.add(new AbstractMap.SimpleEntry<>(node.key, node.value));
        }
        return entries;
    }

    private Collection<Node> nodes() {
        Collection<Node> result = new ArrayList<>();
        collect(root, result);
        return result;
    }

    private void collect(Node node, Collection<Node> result) {
        if (node == null) {
            return;
        }
        collect(node.left, result);
        result.add(node);
        collect(node.right, result);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}
