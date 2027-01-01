package by.it.group551004.fedkovich.lesson12;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.SortedMap;

public class MyRbMap implements SortedMap<Integer, String> {
    private static class Node {
        Integer key;
        String value;
        Node left;
        Node right;
        Node parent;
        boolean red;

        Node() {
        }

        Node(Integer key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node nil;
    private Node root;
    private int size;

    public MyRbMap() {
        nil = new Node();
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;
        nil.red = false;
        root = nil;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil)
            y.left.parent = x;
        y.parent = x.parent;
        if (x.parent == nil)
            root = y;
        else if (x == x.parent.left)
            x.parent.left = y;
        else
            x.parent.right = y;
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != nil)
            x.right.parent = y;
        x.parent = y.parent;
        if (y.parent == nil)
            root = x;
        else if (y == y.parent.left)
            y.parent.left = x;
        else
            y.parent.right = x;
        x.right = y;
        y.parent = x;
    }

    private void insertFixup(Node z) {
        while (z.parent.red) {
            if (z.parent == z.parent.parent.left) {
                Node y = z.parent.parent.right;
                if (y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node y = z.parent.parent.left;
                if (y.red) {
                    z.parent.red = false;
                    y.red = false;
                    z.parent.parent.red = true;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.red = false;
                    z.parent.parent.red = true;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.red = false;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil)
            root = v;
        else if (u == u.parent.left)
            u.parent.left = v;
        else
            u.parent.right = v;
        v.parent = u.parent;
    }

    private Node minimum(Node node) {
        while (node.left != nil)
            node = node.left;
        return node;
    }

    private void deleteFixup(Node x) {
        while (x != root && !x.red) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (!w.left.red && !w.right.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.right.red) {
                        w.left.red = false;
                        w.red = true;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.right.red = false;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.red) {
                    w.red = false;
                    x.parent.red = true;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (!w.left.red && !w.right.red) {
                    w.red = true;
                    x = x.parent;
                } else {
                    if (!w.left.red) {
                        w.right.red = false;
                        w.red = true;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.red = x.parent.red;
                    x.parent.red = false;
                    w.left.red = false;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.red = false;
        nil.red = false;
    }

    private void deleteNode(Node z) {
        Node y = z;
        boolean yRed = y.red;
        Node x;

        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yRed = y.red;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.red = z.red;
        }

        if (!yRed)
            deleteFixup(x);
        size--;
    }

    private Node findNode(Integer key) {
        Node node = root;
        while (node != nil) {
            int cmp = key.compareTo(node.key);
            if (cmp < 0)
                node = node.left;
            else if (cmp > 0)
                node = node.right;
            else
                return node;
        }
        return nil;
    }

    @Override
    public Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public SortedMap<Integer, String> headMap(Integer toKey) {
        if (toKey == null)
            throw new NullPointerException();
        MyRbMap result = new MyRbMap();
        collectHead(root, toKey, result);
        return result;
    }

    private void collectHead(Node node, Integer toKey, MyRbMap result) {
        if (node == nil)
            return;
        if (node.key.compareTo(toKey) < 0) {
            collectHead(node.left, toKey, result);
            result.put(node.key, node.value);
            collectHead(node.right, toKey, result);
        } else {
            collectHead(node.left, toKey, result);
        }
    }

    @Override
    public SortedMap<Integer, String> tailMap(Integer fromKey) {
        if (fromKey == null)
            throw new NullPointerException();
        MyRbMap result = new MyRbMap();
        collectTail(root, fromKey, result);
        return result;
    }

    private void collectTail(Node node, Integer fromKey, MyRbMap result) {
        if (node == nil)
            return;
        if (node.key.compareTo(fromKey) >= 0) {
            collectTail(node.left, fromKey, result);
            result.put(node.key, node.value);
            collectTail(node.right, fromKey, result);
        } else {
            collectTail(node.right, fromKey, result);
        }
    }

    @Override
    public Integer firstKey() {
        if (root == nil)
            throw new NoSuchElementException();
        Node node = root;
        while (node.left != nil)
            node = node.left;
        return node.key;
    }

    @Override
    public Integer lastKey() {
        if (root == nil)
            throw new NoSuchElementException();
        Node node = root;
        while (node.right != nil)
            node = node.right;
        return node.key;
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
        if (key == null)
            throw new NullPointerException();
        if (!(key instanceof Integer))
            return false;
        return findNode((Integer) key) != nil;
    }

    @Override
    public boolean containsValue(Object value) {
        return containsValue(root, value);
    }

    private boolean containsValue(Node node, Object value) {
        if (node == nil)
            return false;
        if (value == null ? node.value == null : value.equals(node.value))
            return true;
        return containsValue(node.left, value) || containsValue(node.right, value);
    }

    @Override
    public String get(Object key) {
        if (key == null)
            throw new NullPointerException();
        if (!(key instanceof Integer))
            return null;
        Node node = findNode((Integer) key);
        return node == nil ? null : node.value;
    }

    @Override
    public String put(Integer key, String value) {
        if (key == null)
            throw new NullPointerException();
        Node y = nil;
        Node x = root;
        int cmp = 0;

        while (x != nil) {
            y = x;
            cmp = key.compareTo(x.key);
            if (cmp < 0)
                x = x.left;
            else if (cmp > 0)
                x = x.right;
            else {
                String old = x.value;
                x.value = value;
                return old;
            }
        }

        Node z = new Node(key, value);
        z.left = nil;
        z.right = nil;
        z.parent = y;

        if (y == nil)
            root = z;
        else if (cmp < 0)
            y.left = z;
        else
            y.right = z;

        z.red = true;
        insertFixup(z);
        size++;
        return null;
    }

    @Override
    public String remove(Object key) {
        if (key == null)
            throw new NullPointerException();
        if (!(key instanceof Integer))
            return null;
        Node z = findNode((Integer) key);
        if (z == nil)
            return null;
        String old = z.value;
        deleteNode(z);
        return old;
    }

    @Override
    public void putAll(Map<? extends Integer, ? extends String> m) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        root = nil;
        size = 0;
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
    public Set<Map.Entry<Integer, String>> entrySet() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        inOrder(root, sb, new boolean[] { true });
        sb.append("}");
        return sb.toString();
    }

    private void inOrder(Node node, StringBuilder sb, boolean[] first) {
        if (node == nil)
            return;
        inOrder(node.left, sb, first);
        if (!first[0])
            sb.append(", ");
        sb.append(node.key).append('=').append(node.value);
        first[0] = false;
        inOrder(node.right, sb, first);
    }
}
