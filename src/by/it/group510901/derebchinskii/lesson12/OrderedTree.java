package by.it.group510901.derebchinskii.lesson12;

import java.util.Objects;

abstract class OrderedTree {
    static final class Node {
        int key;
        String value;
        Node left;
        Node right;
        int height = 1;
        boolean red = true;

        Node(int key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    Node root;
    int size;

    Node find(int key) {
        Node node = root;
        while (node != null && node.key != key) {
            node = key < node.key ? node.left : node.right;
        }
        return node;
    }

    final String put(int key, String value) {
        Node existing = find(key);
        if (existing != null) {
            String old = existing.value;
            existing.value = value;
            return old;
        }
        insert(key, value);
        size++;
        return null;
    }

    final String remove(int key) {
        Node existing = find(key);
        if (existing == null) return null;
        String old = existing.value;
        delete(key);
        size--;
        return old;
    }

    abstract void insert(int key, String value);
    abstract void delete(int key);

    static Node minimum(Node node) {
        while (node != null && node.left != null) node = node.left;
        return node;
    }

    static Node maximum(Node node) {
        while (node != null && node.right != null) node = node.right;
        return node;
    }

    static Node rotateLeft(Node node) {
        Node right = node.right;
        node.right = right.left;
        right.left = node;
        return right;
    }

    static Node rotateRight(Node node) {
        Node left = node.left;
        node.left = left.right;
        left.right = node;
        return left;
    }

    Node neighbor(int key, boolean above, boolean inclusive) {
        Node result = null;
        Node node = root;
        while (node != null) {
            if (node.key == key && inclusive) return node;
            if (above ? node.key > key : node.key < key) {
                result = node;
                node = above ? node.left : node.right;
            } else {
                node = above ? node.right : node.left;
            }
        }
        return result;
    }

    boolean containsValue(Object value) {
        for (Node node = minimum(root); node != null; node = neighbor(node.key, true, false)) {
            if (Objects.equals(value, node.value)) return true;
        }
        return false;
    }
}
