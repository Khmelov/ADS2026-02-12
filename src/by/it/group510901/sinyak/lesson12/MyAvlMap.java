package by.it.group510901.sinyak.lesson12;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyAvlMap<I extends Comparable<I>, S> implements Map<I, S> {

    private Node<I, S> root;
    private int size;

    private static class Node<I extends Comparable<I>, S> {
        private int height;
        private I key;
        private S value;
        private Node<I, S> left;
        private Node<I, S> right;

        Node(I key, S value) {
            this.key = key;
            this.value = value;
            this.height = 1;
        }
    }

    private void updateHeight(Node<I, S> n) {
        if (n != null) {
            n.height = Math.max(height(n.left), height(n.right)) + 1;
        }
    }

    private int height(Node<I, S> n) {
        return n == null ? 0 : n.height;
    }

    private int getBalance(Node<I, S> n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    //     x        y
    //    / \      / \
    //   y   C    A   x
    //  / \          / \
    // A   B        B   C


    private Node<I, S> rotateRight(Node<I, S> x) {
        Node<I, S> y = x.left;
        x.left = y.right;
        y.right = x;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node<I, S> rotateLeft(Node<I, S> y) {
        Node<I, S> x = y.right;
        y.right = x.left;
        x.left = y;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node<I, S> balance(Node<I, S> node) {
        if (node == null) return null;
        updateHeight(node);
        int nodeBalance = getBalance(node);

        if (nodeBalance > 1) { //LL
            if (getBalance(node.left) < 0) { //LR
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (nodeBalance < -1) { //RR
            if (getBalance(node.right) > 0) { //RL
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    @Override
    public String toString() {
        if (root == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrderToString(root, sb);
        sb.delete(sb.length() - 2, sb.length());
        sb.append("}");
        return sb.toString();
    }

    private void inOrderToString(Node<I, S> node, StringBuilder sb) {
        if (node != null) {
            inOrderToString(node.left, sb);
            sb.append(node.key).append("=").append(node.value).append(", ");
            inOrderToString(node.right, sb);
        }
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
    public boolean containsKey(Object key) {
        if (key == null) return false;
        Node<I, S> currNode = root;
        I k = (I) key;
        while (currNode != null) {
            int cmp = k.compareTo(currNode.key);
            if (cmp == 0) {
                return true;
            } else if (cmp < 0) {
                currNode = currNode.left;
            } else {
                currNode = currNode.right;
            }
        }
        return false;
    }

    @Override
    public S get(Object key) {
        if (key == null) return null;
        Node<I, S> currNode = root;
        I k = (I) key;
        while (currNode != null) {
            int cmp = k.compareTo(currNode.key);
            if (cmp == 0) {
                return currNode.value;
            } else if (cmp < 0) {
                currNode = currNode.left;
            } else {
                currNode = currNode.right;
            }
        }
        return null;
    }


    private S oldValue;

    @Override
    public S put(I key, S value) {
        oldValue = null;
        root = put(root, key, value);
        return oldValue;
    }

    private Node<I, S> put(Node<I, S> node, I key, S value) {
        if (node == null) {
            size++;
            return new Node<>(key, value);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = put(node.left, key, value);
        } else if (cmp > 0) {
            node.right = put(node.right, key, value);
        } else {
            oldValue = node.value;
            node.value = value;
            return node;
        }
        return balance(node);
    }

    @Override
    public S remove(Object key) {
        if (key == null) return null;
        oldValue = null;
        I k = (I) key;
        root = remove(root, k);
        return oldValue;
    }

    private Node<I, S> remove(Node<I, S> node, I key) {
        if (node == null) return null;
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = remove(node.left, key);
        } else if (cmp > 0) {
            node.right = remove(node.right, key);
        } else {
            oldValue = node.value;
            size--;
            if (node.left == null) {
                return node.right;
            } else if (node.right == null) {
                return node.left;
            } else {
                Node<I, S> minNode = findMin(node.right);
                node.key = minNode.key;
                node.value = minNode.value;
                node.right = removeMin(node.right);
                size++;
            }
        }
        return balance(node);
    }

    private Node<I, S> findMin(Node<I, S> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    private Node<I, S> removeMin(Node<I, S> node) {
        if (node.left == null) {
            size--;
            return node.right;
        }
        node.left = removeMin(node.left);
        return balance(node);
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public boolean containsValue(Object value) {
        return false;
    }

    @Override
    public void putAll(Map<? extends I, ? extends S> m) {
    }

    @Override
    public Set<I> keySet() {
        return Set.of();
    }

    @Override
    public Collection<S> values() {
        return List.of();
    }

    @Override
    public Set<Entry<I, S>> entrySet() {
        return Set.of();
    }
}