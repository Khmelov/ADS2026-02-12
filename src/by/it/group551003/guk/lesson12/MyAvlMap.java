package by.it.group551003.guk.lesson12;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

public class MyAvlMap implements Map<Integer, String> {

    private static class Node {
        int key;
        String value;
        int height;
        Node left;
        Node right;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private Node root;
    private int size;

    public MyAvlMap() {
        this.root = null;
        this.size = 0;
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean[] first = {true};
        inorder(root, sb, first);
        return sb.append("}").toString();
    }

    private void inorder(Node n, StringBuilder sb, boolean[] first) {
        if (n == null) return;
        inorder(n.left, sb, first);
        if (!first[0]) sb.append(", ");
        sb.append(n.key).append("=").append(n.value);
        first[0] = false;
        inorder(n.right, sb, first);
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null) throw new NullPointerException();
        String[] old = new String[1];
        root = insert(root, key, value, old);
        return old[0];
    }

    private Node insert(Node node, int key, String value, String[] oldValue) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }
        if (key < node.key) {
            node.left = insert(node.left, key, value, oldValue);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value, oldValue);
        } else {
            oldValue[0] = node.value;
            node.value = value;
            return node;
        }
        return rebalance(node);
    }

    @Override
    public String remove(Object key) {
        if (key == null) return null;
        if (!(key instanceof Integer)) return null;
        int k = (Integer) key;
        String[] removed = new String[1];
        root = delete(root, k, removed);
        return removed[0];
    }

    private Node delete(Node node, int key, String[] removed) {
        if (node == null) return null;
        if (key < node.key) {
            node.left = delete(node.left, key, removed);
        } else if (key > node.key) {
            node.right = delete(node.right, key, removed);
        } else {
            removed[0] = node.value;
            size--;
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = min(node.right);
            node.key = successor.key;
            node.value = successor.value;
            // удаляем successor, но БЕЗ уменьшения size (он уже уменьшен выше)
            String[] dummy = new String[1];
            node.right = deleteNoSize(node.right, successor.key, dummy);
        }
        return rebalance(node);
    }

    private Node deleteNoSize(Node node, int key, String[] removed) {
        if (node == null) return null;
        if (key < node.key) {
            node.left = deleteNoSize(node.left, key, removed);
        } else if (key > node.key) {
            node.right = deleteNoSize(node.right, key, removed);
        } else {
            removed[0] = node.value;
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = min(node.right);
            node.key = successor.key;
            node.value = successor.value;
            node.right = deleteNoSize(node.right, successor.key, removed);
        }
        return rebalance(node);
    }

    private Node min(Node n) {
        while (n.left != null) n = n.left;
        return n;
    }

    @Override
    public String get(Object key) {
        if (key == null) return null;
        if (!(key instanceof Integer)) return null;
        Node n = root;
        int k = (Integer) key;
        while (n != null) {
            if (k < n.key) n = n.left;
            else if (k > n.key) n = n.right;
            else return n.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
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


    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private int balanceFactor(Node n) {
        return height(n.left) - height(n.right);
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

    private Node rebalance(Node n) {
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



    @Override
    public boolean containsValue(Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Set<Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }
}