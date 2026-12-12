package by.it.group510901.tsimoshenko.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {

    private Node root;
    private int size;

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        MyRbMap result = new MyRbMap();
        fillTail(root, fromKey, result);
        return result;
    }

    private Node rotateRight(Node h) {
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.red = h.red;
        h.red = true;
        return x;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValueIn(root, value);
    }

    private Node removeNode(Node h, int key) {
        if (key < h.key) {
            if (!isRed(h.left) && !isRed(h.left.left)) {
                h = moveRedLeft(h);
            }
            h.left = removeNode(h.left, key);
        } else {
            if (isRed(h.left)) {
                h = rotateRight(h);
            }
            if (key == h.key && h.right == null) {
                return null;
            }
            if (!isRed(h.right) && !isRed(h.right.left)) {
                h = moveRedRight(h);
            }
            if (key == h.key) {
                Node min = h.right;
                while (min.left != null) {
                    min = min.left;
                }
                h.key = min.key;
                h.value = min.value;
                h.right = removeMin(h.right);
            } else {
                h.right = removeNode(h.right, key);
            }
        }
        return balance(h);
    }

    @Override
    public Set<Integer> keySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Integer firstKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.key;
    }

    private boolean isRed(Node node) {
        return node != null && node.red;
    }

    @Override
    public String put(Integer key, String value) {
        Node existing = find(key);
        if (existing != null) {
            String old = existing.value;
            existing.value = value;
            return old;
        }
        root = putNode(root, key, value);
        root.red = false;
        size++;
        return null;
    }

    private void fillTail(Node node, int fromKey, MyRbMap result) {
        if (node == null) {
            return;
        }
        if (node.key >= fromKey) {
            fillTail(node.left, fromKey, result);
            result.put(node.key, node.value);
        }
        fillTail(node.right, fromKey, result);
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        inOrder(root, sb);
        sb.append("}");
        return sb.toString();
    }

    private Node moveRedLeft(Node h) {
        flipColors(h);
        if (isRed(h.right.left)) {
            h.right = rotateRight(h.right);
            h = rotateLeft(h);
            flipColors(h);
        }
        return h;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public Collection<String> values() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String get(Object key) {
        Node node = find(key);
        if (node == null) {
            return null;
        }
        return node.value;
    }

    private Node balance(Node h) {
        if (isRed(h.right) && !isRed(h.left)) {
            h = rotateLeft(h);
        }
        if (isRed(h.left) && isRed(h.left.left)) {
            h = rotateRight(h);
        }
        if (isRed(h.left) && isRed(h.right)) {
            flipColors(h);
        }
        return h;
    }

    @Override
    public void clear() {
        root = null;
        size = 0;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        MyRbMap result = new MyRbMap();
        fillHead(root, toKey, result);
        return result;
    }

    private Node putNode(Node h, int key, String value) {
        if (h == null) {
            return new Node(key, value, true);
        }
        if (key < h.key) {
            h.left = putNode(h.left, key, value);
        } else if (key > h.key) {
            h.right = putNode(h.right, key, value);
        }
        return balance(h);
    }

    private boolean containsValueIn(Node node, Object value) {
        if (node == null) {
            return false;
        }
        boolean same;
        if (value == null) {
            same = node.value == null;
        } else {
            same = value.equals(node.value);
        }
        return same
                || containsValueIn(node.left, value)
                || containsValueIn(node.right, value);
    }

    @Override
    public int size() {
        return size;
    }

    private void flipColors(Node h) {
        h.red = !h.red;
        h.left.red = !h.left.red;
        h.right.red = !h.right.red;
    }

    @Override
    public String remove(Object key) {
        Node existing = find(key);
        if (existing == null) {
            return null;
        }
        String old = existing.value;
        int k = (Integer) key;

        if (!isRed(root.left) && !isRed(root.right)) {
            root.red = true;
        }
        root = removeNode(root, k);
        if (root != null) {
            root.red = false;
        }
        size--;
        return old;
    }

    @Override
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    private void inOrder(Node node, StringBuilder sb) {
        if (node == null) {
            return;
        }
        inOrder(node.left, sb);
        if (sb.length() > 1) {
            sb.append(", ");
        }
        sb.append(node.key).append("=").append(node.value);
        inOrder(node.right, sb);
    }

    @Override
    public Integer lastKey() {
        if (root == null) {
            throw new NoSuchElementException();
        }
        Node node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.key;
    }

    private Node moveRedRight(Node h) {
        flipColors(h);
        if (isRed(h.left.left)) {
            h = rotateRight(h);
            flipColors(h);
        }
        return h;
    }

    @Override
    public boolean containsKey(Object key) {
        return find(key) != null;
    }

    private Node rotateLeft(Node h) {
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.red = h.red;
        h.red = true;
        return x;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    private void fillHead(Node node, int toKey, MyRbMap result) {
        if (node == null) {
            return;
        }
        fillHead(node.left, toKey, result);
        if (node.key < toKey) {
            result.put(node.key, node.value);
            fillHead(node.right, toKey, result);
        }
    }

    private Node removeMin(Node h) {
        if (h.left == null) {
            return null;
        }
        if (!isRed(h.left) && !isRed(h.left.left)) {
            h = moveRedLeft(h);
        }
        h.left = removeMin(h.left);
        return balance(h);
    }

    private Node find(Object key) {
        if (!(key instanceof Integer)) {
            return null;
        }
        int k = (Integer) key;
        Node node = root;
        while (node != null) {
            if (k < node.key) {
                node = node.left;
            } else if (k > node.key) {
                node = node.right;
            } else {
                return node;
            }
        }
        return null;
    }

    private static class Node {
        int key;
        String value;
        boolean red;
        Node left;
        Node right;

        Node(int key, String value, boolean red) {
            this.key = key;
            this.value = value;
            this.red = red;
        }
    }
}
