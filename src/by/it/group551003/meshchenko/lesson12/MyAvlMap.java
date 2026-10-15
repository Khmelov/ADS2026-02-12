package by.it.group551003.meshchenko.lesson12;

import java.util.*;

public class MyAvlMap implements Map<Integer, String> {
    private static class Node {
        Integer key;
        String value;
        Node left, right;
        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node root;
    private int size;

    public MyAvlMap() {
        root = null;
        size = 0;
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public void clear() { root = null; size = 0; }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        if (root == null) {
            root = new Node(key, value);
            size = 1;
            return null;
        }
        Node current = root;
        Node parent = null;
        while (current != null) {
            parent = current;
            int cmp = key.compareTo(current.key);
            if (cmp < 0) {
                current = current.left;
            } else if (cmp > 0) {
                current = current.right;
            } else {
                String old = current.value;
                current.value = value;
                return old;
            }
        }
        Node newNode = new Node(key, value);
        if (key.compareTo(parent.key) < 0) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        size++;
        return null;
    }

    @Override
    public String get(Object key) {
        if (key == null) return null;
        Node current = root;
        while (current != null) {
            int cmp = ((Integer) key).compareTo(current.key);
            if (cmp < 0) current = current.left;
            else if (cmp > 0) current = current.right;
            else return current.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }

    @Override
    public String remove(Object key) {
        if (key == null) return null;
        Node parent = null;
        Node current = root;
        while (current != null) {
            int cmp = ((Integer) key).compareTo(current.key);
            if (cmp < 0) {
                parent = current;
                current = current.left;
            } else if (cmp > 0) {
                parent = current;
                current = current.right;
            } else {
                String old = current.value;
                if (current.left == null && current.right == null) {
                    if (parent == null) root = null;
                    else if (parent.left == current) parent.left = null;
                    else parent.right = null;
                } else if (current.left == null) {
                    if (parent == null) root = current.right;
                    else if (parent.left == current) parent.left = current.right;
                    else parent.right = current.right;
                } else if (current.right == null) {
                    if (parent == null) root = current.left;
                    else if (parent.left == current) parent.left = current.left;
                    else parent.right = current.left;
                } else {
                    Node succParent = current;
                    Node succ = current.right;
                    while (succ.left != null) {
                        succParent = succ;
                        succ = succ.left;
                    }
                    current.key = succ.key;
                    current.value = succ.value;
                    if (succParent.left == succ) succParent.left = succ.right;
                    else succParent.right = succ.right;
                }
                size--;
                return old;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        if (size == 0) return "{}";
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        return sb.append("}").toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) return;
        inOrder(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        inOrder(node.right, sb);
    }

    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
}