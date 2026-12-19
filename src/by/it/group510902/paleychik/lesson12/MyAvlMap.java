package by.it.group510902.paleychik.lesson12;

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


    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int getBalance(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private void updateHeight(Node n) {
        int leftH = height(n.left);
        int rightH = height(n.right);
        n.height = 1 + (leftH > rightH ? leftH : rightH);
    }

    private Node rotateRight(Node node) {
        Node leftChild = node.left;
        Node subTree = leftChild.right;

        leftChild.right = node;
        node.left = subTree;

        updateHeight(node);
        updateHeight(leftChild);

        return leftChild;
    }

    private Node rotateLeft(Node node) {
        Node rightChild = node.right;
        Node subTree = rightChild.left;

        rightChild.left = node;
        node.right = subTree;

        updateHeight(node);
        updateHeight(rightChild);

        return rightChild;
    }

    private Node balance(Node node) {
        updateHeight(node);
        int balanceFactor = getBalance(node);

        if (balanceFactor > 1) {
            if (getBalance(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }


        if (balanceFactor < -1) {
            if (getBalance(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }

        return node;
    }

    private String oldValueOnPut;

    private Node insert(Node node, int key, String value) {
        if (node == null) {
            size++;
            return new Node(key, value);
        }

        if (key < node.key) {
            node.left = insert(node.left, key, value);
        } else if (key > node.key) {
            node.right = insert(node.right, key, value);
        } else {
            oldValueOnPut = node.value;
            node.value = value;
            return node;
        }

        return balance(node);
    }

    private Node findMin(Node node) {
        return node.left == null ? node : findMin(node.left);
    }

    private String removedValue;

    private Node delete(Node node, int key) {
        if (node == null) {
            return null;
        }

        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            removedValue = node.value;
            size--;

            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            }

            Node minRight = findMin(node.right);
            node.key = minRight.key;
            node.value = minRight.value;

            node.right = deleteMin(node.right);
        }

        return balance(node);
    }

    private Node deleteMin(Node node) {
        if (node.left == null) {
            return node.right;
        }
        node.left = deleteMin(node.left);
        return balance(node);
    }

    private void inOrderToString(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrderToString(node.left, sb);

        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(node.key).append("=").append(node.value);

        inOrderToString(node.right, sb);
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
        if (key == null) {
            return false;
        }
        int k = (Integer) key;
        Node curr = root;
        while (curr != null) {
            if (k < curr.key) {
                curr = curr.left;
            } else if (k > curr.key) {
                curr = curr.right;
            } else {
                return true;
            }
        }
        return false;
    }

    @Override
    public String get(Object key) {
        if (key == null) {
            return null;
        }
        int k = (Integer) key;
        Node curr = root;
        while (curr != null) {
            if (k < curr.key) {
                curr = curr.left;
            } else if (k > curr.key) {
                curr = curr.right;
            } else {
                return curr.value;
            }
        }
        return null;
    }

    @Override
    public String put(Integer key, String value) {
        oldValueOnPut = null;
        root = insert(root, key, value);
        return oldValueOnPut;
    }

    @Override
    public String remove(Object key) {
        if (key == null || root == null) {
            return null;
        }
        removedValue = null;
        root = delete(root, (Integer) key);
        return removedValue;
    }

    @Override
    public String toString() {
        if (size == 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder("{");
        inOrderToString(root, sb);
        sb.append("}");
        return sb.toString();
    }


    @Override public boolean containsValue(Object value) { throw new UnsupportedOperationException(); }
    @Override public void putAll(Map<? extends Integer, ? extends String> m) { throw new UnsupportedOperationException(); }
    @Override public Set<Integer> keySet() { throw new UnsupportedOperationException(); }
    @Override public Collection<String> values() { throw new UnsupportedOperationException(); }
    @Override public Set<Entry<Integer, String>> entrySet() { throw new UnsupportedOperationException(); }
}