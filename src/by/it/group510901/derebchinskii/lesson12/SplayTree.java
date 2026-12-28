package by.it.group510901.derebchinskii.lesson12;

final class SplayTree extends OrderedTree {
    @Override Node find(int key) {
        splay(key);
        return root != null && root.key == key ? root : null;
    }

    private void splay(int key) {
        if (root == null) return;
        Node pivot = root;
        Node header = new Node(0, null);
        Node smaller = header;
        Node larger = header;

        // Partition the search path and reattach both parts around the accessed node.
        while (key != pivot.key) {
            if (key < pivot.key) {
                if (pivot.left == null) break;
                if (key < pivot.left.key) pivot = rotateRight(pivot);
                if (pivot.left == null) break;
                larger.left = pivot;
                larger = pivot;
                pivot = pivot.left;
            } else {
                if (pivot.right == null) break;
                if (key > pivot.right.key) pivot = rotateLeft(pivot);
                if (pivot.right == null) break;
                smaller.right = pivot;
                smaller = pivot;
                pivot = pivot.right;
            }
        }

        smaller.right = pivot.left;
        larger.left = pivot.right;
        pivot.left = header.right;
        pivot.right = header.left;
        root = pivot;
    }

    @Override void insert(int key, String value) {
        Node node = new Node(key, value);
        if (root != null && key < root.key) {
            node.left = root.left;
            node.right = root;
            root.left = null;
        } else if (root != null) {
            node.right = root.right;
            node.left = root;
            root.right = null;
        }
        root = node;
    }

    @Override void delete(int key) {
        Node right = root.right;
        root = root.left;
        if (root == null) {
            root = right;
        } else {
            splay(key);
            root.right = right;
        }
    }
}
