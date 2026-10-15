package by.it.group551003.meshchenko.lesson12;

import java.util.*;

public class MyRbMap implements SortedMap<Integer, String> {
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

    public MyRbMap() {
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
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == null) return false;
        if (value == null ? node.value == null : value.equals(node.value)) {
            return true;
        }
        return containsValue(node.left, value) || containsValue(node.right, value);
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

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap sub = new MyRbMap();
        addToSub(root, sub, toKey, true);
        return sub;
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap sub = new MyRbMap();
        addToSub(root, sub, fromKey, false);
        return sub;
    }

    private void addToSub(Node node, MyRbMap sub, Integer key, boolean head) {
        if (node == null) return;
        addToSub(node.left, sub, key, head);
        if (head) {
            if (node.key.compareTo(key) < 0) sub.put(node.key, node.value);
        } else {
            if (node.key.compareTo(key) >= 0) sub.put(node.key, node.value);
        }
        addToSub(node.right, sub, key, head);
    }

    @Override
    public Integer firstKey() {
        if (root == null) throw new NoSuchElementException();
        Node current = root;
        while (current.left != null) current = current.left;
        return current.key;
    }

    @Override
    public Integer lastKey() {
        if (root == null) throw new NoSuchElementException();
        Node current = root;
        while (current.right != null) current = current.right;
        return current.key;
    }

    @Override public Comparator<? super Integer> comparator() { throw new UnsupportedOperationException(); }
    @Override public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
}