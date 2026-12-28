package by.it.group551002.shender.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private class Node {
        Integer key;
        String value;
        int height;
        Node left, right;

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    private int height(Node n) { return n == null ? 0 : n.height; }
    private int balance(Node n) { return n == null ? 0 : height(n.left) - height(n.right); }
    private void updateHeight(Node n) { n.height = 1 + Math.max(height(n.left), height(n.right)); }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node leftRotate(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balanceNode(Node n) {
        updateHeight(n);
        int balance = balance(n);
        if (balance > 1) {
            if (balance(n.left) < 0) n.left = leftRotate(n.left);
            return rightRotate(n);
        }
        if (balance < -1) {
            if (balance(n.right) > 0) n.right = rightRotate(n.right);
            return leftRotate(n);
        }
        return n;
    }

    @Override
    public String put(Integer key, String value) {
        String[] oldValue = new String[1];
        root = putNode(root, key, value, oldValue);
        return oldValue[0];
    }

    private Node putNode(Node node, Integer key, String value, String[] oldValue) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) node.left = putNode(node.left, key, value, oldValue);
        else if (cmp > 0) node.right = putNode(node.right, key, value, oldValue);
        else {
            oldValue[0] = node.value;
            node.value = value;
            return node;
        }
        return balanceNode(node);
    }

    @Override
    public String remove(Object key) {
        String[] removedValue = new String[1];
        root = removeNode(root, (Integer) key, removedValue);
        return removedValue[0];
    }

    private Node removeNode(Node node, Integer key, String[] removedValue) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) node.left = removeNode(node.left, key, removedValue);
        else if (cmp > 0) node.right = removeNode(node.right, key, removedValue);
        else {
            removedValue[0] = node.value;
            size--;
            if (node.left == null || node.right == null) {
                return (node.left != null) ? node.left : node.right;
            }
            Node minNode = getMin(node.right);
            node.key = minNode.key;
            node.value = minNode.value;
            size++;
            node.right = removeNode(node.right, minNode.key, new String[1]);
        }
        return balanceNode(node);
    }

    private Node getMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    @Override
    public String get(Object key) {
        Node current = root;
        Integer k = (Integer) key;
        while (current != null) {
            int cmp = k.compareTo(current.key);
            if (cmp < 0) current = current.left;
            else if (cmp > 0) current = current.right;
            else return current.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) { return get(key) != null; }

    @Override
    public int size() { return size; }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb);
        if (sb.length() > 1) sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node != null) {
            inOrder(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrder(node.right, sb);
        }
    }
    @Override public boolean containsValue(Object value) { return false; }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) {}
    @Override public Set<Integer> keySet() { return null; }
    @Override public Collection<String> values() { return null; }
    @Override public Set<Entry<Integer, String>> entrySet() { return null; }
}
