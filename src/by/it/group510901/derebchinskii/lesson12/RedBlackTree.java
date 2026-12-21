package by.it.group510901.derebchinskii.lesson12;

final class RedBlackTree extends OrderedTree {
    private boolean red(Node node) { return node != null && node.red; }

    private Node turnLeft(Node node) {
        Node top = rotateLeft(node);
        top.red = node.red;
        node.red = true;
        return top;
    }

    private Node turnRight(Node node) {
        Node top = rotateRight(node);
        top.red = node.red;
        node.red = true;
        return top;
    }

    private void flipColors(Node node) {
        node.red = !node.red;
        node.left.red = !node.left.red;
        node.right.red = !node.right.red;
    }

    private Node balance(Node node) {
        if (red(node.right) && !red(node.left)) node = turnLeft(node);
        if (red(node.left) && red(node.left.left)) node = turnRight(node);
        if (red(node.left) && red(node.right)) flipColors(node);
        return node;
    }

    @Override void insert(int key, String value) {
        root = insert(root, key, value);
        root.red = false;
    }

    private Node insert(Node node, int key, String value) {
        if (node == null) return new Node(key, value);
        if (key < node.key) node.left = insert(node.left, key, value);
        else node.right = insert(node.right, key, value);
        return balance(node);
    }

    // Before descending, move a red link into a child with two black links.
    private Node moveRedLeft(Node node) {
        flipColors(node);
        if (red(node.right.left)) {
            node.right = turnRight(node.right);
            node = turnLeft(node);
            flipColors(node);
        }
        return node;
    }

    private Node moveRedRight(Node node) {
        flipColors(node);
        if (red(node.left.left)) {
            node = turnRight(node);
            flipColors(node);
        }
        return node;
    }

    @Override void delete(int key) {
        if (!red(root.left) && !red(root.right)) root.red = true;
        root = delete(root, key);
        if (root != null) root.red = false;
    }

    private Node delete(Node node, int key) {
        if (key < node.key) {
            if (!red(node.left) && !red(node.left.left)) node = moveRedLeft(node);
            node.left = delete(node.left, key);
        } else {
            if (red(node.left)) node = turnRight(node);
            if (key == node.key && node.right == null) return null;
            if (!red(node.right) && !red(node.right.left)) node = moveRedRight(node);
            if (key == node.key) {
                Node successor = minimum(node.right);
                node.key = successor.key;
                node.value = successor.value;
                node.right = deleteMinimum(node.right);
            } else {
                node.right = delete(node.right, key);
            }
        }
        return balance(node);
    }

    private Node deleteMinimum(Node node) {
        if (node.left == null) return null;
        if (!red(node.left) && !red(node.left.left)) node = moveRedLeft(node);
        node.left = deleteMinimum(node.left);
        return balance(node);
    }
}
