package by.it.group510901.derebchinskii.lesson12;

final class AvlTree extends OrderedTree {
    @Override void insert(int key, String value) { root = insert(root, key, value); }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value);
        if (key < node.key) node.left = insert(node.left, key, value);
        else node.right = insert(node.right, key, value);
        return balance(node);
    }

    @Override void delete(int key) { root = delete(root, key); }

    private Node delete(Node node, int key) {
        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;
            Node successor = minimum(node.right);
            node.key = successor.key;
            node.value = successor.value;
            node.right = delete(node.right, successor.key);
        }
        return balance(node);
    }

    private int height(Node node) { return node == null ? 0 : node.height; }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int difference(Node node) { return height(node.left) - height(node.right); }

    private Node turnLeft(Node node) {
        Node top = rotateLeft(node);
        updateHeight(node);
        updateHeight(top);
        return top;
    }

    private Node turnRight(Node node) {
        Node top = rotateRight(node);
        updateHeight(node);
        updateHeight(top);
        return top;
    }

    private Node balance(Node node) {
        updateHeight(node);
        if (difference(node) > 1) {
            if (difference(node.left) < 0) node.left = turnLeft(node.left);
            return turnRight(node);
        }
        if (difference(node) < -1) {
            if (difference(node.right) > 0) node.right = turnRight(node.right);
            return turnLeft(node);
        }
        return node;
    }
}
