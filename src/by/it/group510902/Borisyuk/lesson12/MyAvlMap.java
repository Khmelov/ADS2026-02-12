package by.it.group510902.Borisyuk.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        Node left, right;
        int height;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private int getBalance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        if (node != null) {
            node.height = Math.max(height(node.left), height(node.right)) + 1;
        }
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balanceNode(Node node) {
        if (node == null) return null;
        updateHeight(node);
        int balance = getBalance(node);

        if (balance > 1 && getBalance(node.left) >= 0) return rotateRight(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return rotateLeft(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    @Override public int size() { return size; }
    @Override public boolean isEmpty() { return size == 0; }
    @Override public void clear() { root = null; size = 0; }
    @Override public boolean containsKey(Object key) { return get(key) != null; }

    @Override
    public String get(Object key) {
        if (!(key instanceof Integer)) return null;
        int intKey = (Integer) key;
        Node current = root;
        while (current != null) {
            if (intKey == current.key) return current.value;
            current = (intKey < current.key) ? current.left : current.right;
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        String old = get(key);
        root = putHelper(root, key, value);
        return old;
    }

    private Node putHelper(Node node, int key, String value) {
        if (node == null) { size++; return new Node(key, value); }
        if (key == node.key) { node.value = value; return node; }
        if (key < node.key) node.left = putHelper(node.left, key, value);
        else node.right = putHelper(node.right, key, value);
        return balanceNode(node);
    }

    @Override
    public String remove(Object key) {
        if (!(key instanceof Integer)) return null;
        int intKey = (Integer) key;
        String old = get(intKey);
        if (old != null) root = removeHelper(root, intKey);
        return old;
    }

    private Node removeHelper(Node node, int key) {
        if (node == null) return null;
        if (key < node.key) node.left = removeHelper(node.left, key);
        else if (key > node.key) node.right = removeHelper(node.right, key);
        else {
            size--;
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node minNode = node.right;
            while (minNode.left != null) minNode = minNode.left;
            node.key = minNode.key;
            node.value = minNode.value;
            node.right = removeHelper(node.right, minNode.key);
        }
        return balanceNode(node);
    }

    @Override
    public String toString() {
        if (isEmpty()) return "{}";
        StringBuilder sb = new StringBuilder("{");
        toStringHelper(root, sb);
        sb.setLength(sb.length() - 2);
        sb.append("}");
        return sb.toString();
    }

    private void toStringHelper(Node node, StringBuilder sb) {
        if (node == null) return;
        toStringHelper(node.left, sb);
        sb.append(node.key).append("=").append(node.value).append(", ");
        toStringHelper(node.right, sb);
    }

    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Map.Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}
